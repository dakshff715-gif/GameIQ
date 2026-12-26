package com.example.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.HistoryPeriod
import com.example.ui.components.ComparisonBarChart
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonStatCard
import com.example.ui.components.PerformanceLineChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SourceBadge
import com.example.ui.components.TrendBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldGain
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameIQUiSnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PerformanceHistoryScreen(
    snapshot: GameIQUiSnapshot,
    onDeleteMatch: (Long) -> Unit
) {
    var selectedPeriod by remember { mutableStateOf(HistoryPeriod.DAILY) }
    val metrics = snapshot.dashboardMetrics
    val matches = snapshot.matches
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }

    val filteredMatches = remember(matches, selectedPeriod) {
        val now = System.currentTimeMillis()
        val windowMs = when (selectedPeriod) {
            HistoryPeriod.DAILY -> 7L * 86_400_000L
            HistoryPeriod.WEEKLY -> 28L * 86_400_000L
            HistoryPeriod.MONTHLY -> 180L * 86_400_000L
        }
        matches.filter { (now - it.playedAtMillis) <= windowMs }.ifEmpty { matches }
    }

    val barPoints = remember(filteredMatches, selectedPeriod) {
        when (selectedPeriod) {
            HistoryPeriod.DAILY -> filteredMatches.take(6).reversed().mapIndexed { idx, m ->
                "M${idx + 1}" to m.performanceScore.toFloat()
            }
            HistoryPeriod.WEEKLY -> {
                val chunks = filteredMatches.chunked(2).take(4).reversed()
                chunks.mapIndexed { idx, list ->
                    "W${idx + 1}" to list.map { it.performanceScore }.average().toFloat()
                }
            }
            HistoryPeriod.MONTHLY -> {
                val chunks = filteredMatches.chunked(3).take(4).reversed()
                chunks.mapIndexed { idx, list ->
                    "Mo${idx + 1}" to list.map { it.performanceScore }.average().toFloat()
                }
            }
        }
    }

    val linePoints = filteredMatches.take(12).reversed().mapIndexed { idx, m ->
        "#${idx + 1}" to m.performanceScore.toFloat()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader(
                title = "Performance History",
                subtitle = "${snapshot.selectedGame.displayName} • Daily, Weekly & Monthly Telemetry"
            )
            TrendBadge(trend = metrics.trendDirection)
        }

        // Period Filter Chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HistoryPeriod.entries.forEach { period ->
                FilterChip(
                    selected = selectedPeriod == period,
                    onClick = { selectedPeriod = period },
                    label = { Text(period.label) },
                    modifier = Modifier.testTag("history_period_${period.name.lowercase()}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyan.copy(alpha = 0.2f),
                        selectedLabelColor = CyberCyan
                    )
                )
            }
        }

        // Improvement Score & Trend Summary
        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("IMPROVEMENT SCORE", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                    Text(
                        text = "${metrics.improvementScore}/100 • ${metrics.trendDirection.label}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (metrics.trendDirection.name) {
                            "IMPROVING" -> "Recent matches outperform your earlier baseline. Keep locking in warm-ups."
                            "DECLINING" -> "Recent dip detected — run a Training Center reset & review cover mistakes."
                            else -> "Steady consistency across recent sessions. Push peak damage to break plateau."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        // Personal Best Records
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonStatCard(
                title = "Best Kills",
                value = "${metrics.bestKills}",
                subtitle = "Single match record",
                icon = Icons.Filled.MilitaryTech,
                accentColor = CyberCyan,
                modifier = Modifier.weight(1f)
            )
            NeonStatCard(
                title = "Peak Damage",
                value = "${metrics.peakDamage}",
                subtitle = "Best win streak: ${metrics.bestWinStreak}",
                icon = Icons.Filled.EmojiEvents,
                accentColor = AmberGold,
                modifier = Modifier.weight(1f)
            )
        }

        // Charts
        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
            SectionHeader(
                title = "${selectedPeriod.label} Comparison",
                subtitle = "Average GameIQ match score across ${selectedPeriod.label.lowercase()} intervals"
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (barPoints.isEmpty()) {
                Text("Log matches in My Statistics to populate comparison bars.", color = TextMuted)
            } else {
                ComparisonBarChart(bars = barPoints)
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
            SectionHeader("Rank & Score Progression", "Chronological score evolution")
            Spacer(modifier = Modifier.height(8.dp))
            PerformanceLineChart(points = linePoints, accentColor = snapshot.selectedGame.accentColor)
        }

        // Match History Timeline
        SectionHeader("Match Performance History", "${matches.size} matches logged for ${snapshot.selectedGame.shortName}")
        if (matches.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = TextMuted) {
                Text(
                    text = "No match records logged yet. Use My Statistics -> Match History to add or batch-import matches.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            matches.forEach { match ->
                val resultColor = if (match.won) EmeraldGain else CrimsonAlert
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = resultColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = match.matchLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                SourceBadge(source = match.source)
                            }
                            Text(
                                text = "${if (match.won) "WIN" else "#${match.placement}"} • ${match.rankAtMatch} • ${dateFormat.format(Date(match.playedAtMillis))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = resultColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${match.kills}K / ${match.deaths}D • ${match.damage} DMG • ${match.headshotPercent.toInt()}% HS • Score ${match.performanceScore}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = { onDeleteMatch(match.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete match",
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
