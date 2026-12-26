package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AiAnalysisReport
import com.example.domain.model.StructuredRecommendation
import com.example.domain.model.UiState
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGain
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameIQUiSnapshot

@Composable
fun AiAnalysisScreen(
    snapshot: GameIQUiSnapshot,
    analysisState: UiState<AiAnalysisReport>,
    isPlaceholderAi: Boolean,
    onRunAnalysis: () -> Unit,
    onGoToStatsInput: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "AI Gaming Analysis Engine",
            subtitle = "Deep performance diagnostics & 5-step corrective coaching for ${snapshot.selectedGame.displayName}."
        )

        if (isPlaceholderAi) {
            FirebaseNoticeBanner()
        }

        Button(
            onClick = onRunAnalysis,
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("run_ai_analysis_button")
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Analyze ${snapshot.selectedGame.shortName} Performance", fontWeight = FontWeight.Bold)
        }

        when (analysisState) {
            is UiState.Idle -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
                    Text(
                        text = "Ready to Audit Your Gameplay",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap the button above to inspect your weak areas, strong areas, combat/survival/accuracy metrics, and receive a 5-part improvement blueprint.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            is UiState.Loading -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = CyberCyan, modifier = Modifier.size(24.dp))
                        Text("Evaluating combat, survival, and accuracy telemetry...", color = TextPrimary)
                    }
                }
            }

            is UiState.Error -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CrimsonAlert) {
                    Text(analysisState.message, color = CrimsonAlert, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onGoToStatsInput,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid)
                    ) {
                        Text("Enter or Scan Stats First", fontWeight = FontWeight.Bold)
                    }
                }
            }

            is UiState.Success -> {
                val report = analysisState.data

                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
                    Text(
                        text = "Executive Diagnostic • ${report.gameDisplayName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(report.overallSummary, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                }

                // Strong & Weak Areas
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = EmeraldGain) {
                    Text("Strong Areas", style = MaterialTheme.typography.titleMedium, color = EmeraldGain, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    report.strongAreas.forEach { item ->
                        Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldGain, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CrimsonAlert) {
                    Text("Weak Areas & Bottlenecks", style = MaterialTheme.typography.titleMedium, color = CrimsonAlert, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    report.weakAreas.forEach { item ->
                        Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }

                // 5 Pillar Diagnostics
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = ElectricBlue) {
                    Text("5-Axis Telemetry Diagnostics", style = MaterialTheme.typography.titleMedium, color = ElectricBlue, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    DiagnosticRow("Consistency", report.consistencyAssessment)
                    DiagnosticRow("Accuracy", report.accuracyAssessment)
                    DiagnosticRow("Combat", report.combatAssessment)
                    DiagnosticRow("Survival", report.survivalAssessment)
                    DiagnosticRow("Teamplay", report.teamAssessment)
                }

                // 5-Part Structured Recommendations (Important Feature #14)
                SectionHeader(
                    title = "5-Step Corrective Coaching Plan",
                    subtitle = "What's wrong, why it matters, what to improve, how to practice, and how to measure."
                )
                report.recommendations.forEach { rec ->
                    StructuredRecommendationCard(rec)
                }

                // Game-Specific Mechanics Advice
                SectionHeader(
                    title = "${snapshot.selectedGame.shortName} Pro Playbook",
                    subtitle = "Sensitivity, HUD, loadouts, and game-specific mechanics"
                )
                report.gameSpecificSections.forEach { sec ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                        Text(sec.heading, style = MaterialTheme.typography.titleMedium, color = NeonPurple, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        sec.items.forEach { bullet ->
                            Text("• $bullet", style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, text: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = CyberCyan)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}

@Composable
private fun StructuredRecommendationCard(rec: StructuredRecommendation) {
    val priorityColor = when (rec.priority) {
        "HIGH" -> CrimsonAlert
        "MEDIUM" -> AmberGold
        else -> EmeraldGain
    }
    GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = priorityColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(rec.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(priorityColor.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("${rec.priority} PRIORITY", style = MaterialTheme.typography.labelSmall, color = priorityColor, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        FivePartItem("1. What you're doing wrong", rec.whatIsWrong, CrimsonAlert)
        FivePartItem("2. Why it affects performance", rec.whyItAffectsPerformance, AmberGold)
        FivePartItem("3. What to improve", rec.whatToImprove, CyberCyan)
        FivePartItem("4. How to practice it", rec.howToPractice, ElectricBlue)
        FivePartItem("5. How to measure improvement", rec.howToMeasure, EmeraldGain)
    }
}

@Composable
private fun FivePartItem(title: String, body: String, color: Color) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = color)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}
