package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.GameCatalog
import com.example.ui.components.SectionHeader
import com.example.ui.components.SourceBadge
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.GlassCardSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameIQUiSnapshot
import java.util.Locale

@Composable
fun SelectGameScreen(
    snapshot: GameIQUiSnapshot,
    isWideLayout: Boolean,
    onSelectGame: (String) -> Unit
) {
    val profilesByGame = snapshot.allGameProfiles.associateBy { it.gameId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        SectionHeader(
            title = "Select Your Game",
            subtitle = "Each title maintains an independent stats profile, match history, training plan, and AI coach context."
        )
        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isWideLayout) 3 else 1),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(GameCatalog.games, key = { it.id }) { game ->
                val isSelected = game.id == snapshot.selectedGame.id
                val profile = profilesByGame[game.id]
                val title = if (game.id == "other" && !profile?.customGameName.isNullOrBlank()) {
                    "${game.displayName}: ${profile?.customGameName}"
                } else {
                    game.displayName
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectGame(game.id) }
                        .testTag("select_game_${game.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) GlassCardElevated else GlassCardSurface.copy(alpha = 0.85f),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) game.accentColor else Color.White.copy(alpha = 0.08f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(game.accentColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SportsEsports,
                                    contentDescription = game.displayName,
                                    tint = game.accentColor
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${game.category.label} • ${game.apiSupportLevel.badgeText}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = game.accentColor
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Active game",
                                    tint = CyberCyan
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (profile != null && profile.hasStats) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${profile.rankTier} • ${profile.totalMatches} matches • ${String.format(Locale.US, "%.2f", profile.kdRatio)} K/D",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                SourceBadge(source = profile.source)
                            }
                        } else {
                            Text(
                                text = "No stats saved yet — tap to activate & import stats.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
