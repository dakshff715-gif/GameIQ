package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldGain
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameIQUiSnapshot
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class DrillPhase { IDLE, WAITING, GO, RESULT, TOO_EARLY }

@Composable
fun TrainingCenterScreen(
    snapshot: GameIQUiSnapshot,
    onToggleTask: (Long, Boolean) -> Unit,
    onSaveReactionTime: (Long) -> Unit
) {
    val tasks = snapshot.trainingTasks
    val completedCount = tasks.count { it.completed }
    val completionRatio = if (tasks.isNotEmpty()) completedCount.toFloat() / tasks.size.toFloat() else 0f

    // Interactive Reaction-Time Exercise State
    var drillPhase by remember { mutableStateOf(DrillPhase.IDLE) }
    var goTimestampNanos by remember { mutableLongStateOf(0L) }
    var lastReactionMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(drillPhase) {
        if (drillPhase == DrillPhase.WAITING) {
            delay(Random.nextLong(1400L, 3400L))
            goTimestampNanos = System.nanoTime()
            drillPhase = DrillPhase.GO
        }
    }

    val bestReactionMs = snapshot.reactionBenchmarks.minOfOrNull { it.reactionMs }
    val avgReactionMs = if (snapshot.reactionBenchmarks.isNotEmpty()) {
        snapshot.reactionBenchmarks.map { it.reactionMs }.average().toLong()
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Arena Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_training_arena),
                contentDescription = "Training arena banner",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(ObsidianVoid.copy(alpha = 0.45f), ObsidianVoid.copy(alpha = 0.9f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "TRAINING CENTER • ${snapshot.selectedGame.shortName.uppercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
                Text(
                    text = "$completedCount / ${tasks.size} Drills Completed",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { completionRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = CyberCyan,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
            }
        }

        // Interactive Reaction-Time Exercise
        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = CyberCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reaction-Time Exercise", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "Best: ${bestReactionMs?.let { "${it}ms" } ?: "--"} • Avg: ${avgReactionMs?.let { "${it}ms" } ?: "--"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberGold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            val padColor = when (drillPhase) {
                DrillPhase.IDLE -> GlassCardElevated
                DrillPhase.WAITING -> CrimsonAlert.copy(alpha = 0.35f)
                DrillPhase.GO -> EmeraldGain.copy(alpha = 0.45f)
                DrillPhase.RESULT -> CyberCyan.copy(alpha = 0.22f)
                DrillPhase.TOO_EARLY -> AmberGold.copy(alpha = 0.28f)
            }
            val padTitle = when (drillPhase) {
                DrillPhase.IDLE -> "TAP TO START REACTION DRILL"
                DrillPhase.WAITING -> "WAIT FOR GREEN..."
                DrillPhase.GO -> "TAP NOW!"
                DrillPhase.RESULT -> "${lastReactionMs} ms — TAP TO RETRY"
                DrillPhase.TOO_EARLY -> "TOO EARLY! TAP TO RETRY"
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        when (drillPhase) {
                            DrillPhase.IDLE, DrillPhase.RESULT, DrillPhase.TOO_EARLY -> {
                                drillPhase = DrillPhase.WAITING
                            }
                            DrillPhase.WAITING -> {
                                drillPhase = DrillPhase.TOO_EARLY
                            }
                            DrillPhase.GO -> {
                                val elapsedMs = ((System.nanoTime() - goTimestampNanos) / 1_000_000L).coerceAtLeast(1L)
                                lastReactionMs = elapsedMs
                                onSaveReactionTime(elapsedMs)
                                drillPhase = DrillPhase.RESULT
                            }
                        }
                    }
                    .testTag("reaction_drill_pad"),
                shape = RoundedCornerShape(16.dp),
                color = padColor,
                border = BorderStroke(1.5.dp, CyberCyan.copy(alpha = 0.45f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = padTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Daily Tasks & 7-Day Plan
        SectionHeader(
            title = "Daily Aim, Movement & 7-Day Plan",
            subtitle = "Check off tasks after completing them in-game to build mechanical consistency."
        )

        tasks.forEach { task ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = if (task.completed) EmeraldGain else NeonPurple
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = task.completed,
                        onCheckedChange = { checked -> onToggleTask(task.id, checked) },
                        colors = CheckboxDefaults.colors(checkedColor = CyberCyan, checkmarkColor = ObsidianVoid),
                        modifier = Modifier.testTag("training_task_${task.id}")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "DAY ${task.dayNumber} • ${task.category.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (task.completed) EmeraldGain else CyberCyan
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Timer, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${task.durationMinutes}m", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
