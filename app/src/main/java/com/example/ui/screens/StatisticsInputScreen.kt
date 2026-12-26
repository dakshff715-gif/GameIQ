package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.model.ApiSupportLevel
import com.example.domain.model.OcrExtractionResult
import com.example.domain.model.StatSource
import com.example.domain.model.UiState
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SourceBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldGain
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameIQUiSnapshot

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StatisticsInputScreen(
    snapshot: GameIQUiSnapshot,
    ocrState: UiState<OcrExtractionResult>,
    apiLookupState: UiState<String>,
    onSaveStats: (
        gameId: String,
        customGameName: String,
        playerTagId: String,
        apiNote: String,
        rankTier: String,
        level: Int,
        totalMatches: Int,
        wins: Int,
        winRatePercent: Double,
        kdRatio: Double,
        headshotPercent: Double,
        avgDamage: Double,
        accuracyPercent: Double,
        survivalRatePercent: Double,
        teamPlayScore: Double,
        source: StatSource
    ) -> Unit,
    onScanScreenshot: (Uri) -> Unit,
    onVerifyMinecraftId: (String) -> Unit,
    onAddMatchLog: (String, Int, Int, Int, Double, Double, Boolean, Int) -> Unit,
    onImportMatchesCsv: (String) -> Unit
) {
    val game = snapshot.selectedGame
    val profile = snapshot.activeProfile

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Manual, 1=OCR, 2=Player ID, 3=Matches

    // Manual fields synced to active game profile
    var customGameName by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.customGameName ?: "") }
    var playerTagId by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.playerTagId ?: "") }
    var apiNote by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.apiVerificationNote ?: "") }
    var rankTier by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.rankTier ?: game.defaultRankTiers.first()) }
    var levelText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf((profile?.level ?: 1).toString()) }
    var matchesText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.totalMatches?.takeIf { it > 0 }?.toString() ?: "") }
    var winsText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.wins?.takeIf { it > 0 }?.toString() ?: "") }
    var winRateText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.winRatePercent?.takeIf { it > 0 }?.toString() ?: "") }
    var kdText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.kdRatio?.takeIf { it > 0 }?.toString() ?: "") }
    var hsText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.headshotPercent?.takeIf { it > 0 }?.toString() ?: "") }
    var dmgText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.avgDamage?.takeIf { it > 0 }?.toString() ?: "") }
    var accText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.accuracyPercent?.takeIf { it > 0 }?.toString() ?: "") }
    var survivalText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.survivalRatePercent?.takeIf { it > 0 }?.toString() ?: "60") }
    var teamText by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.teamPlayScore?.toInt()?.toString() ?: "75") }

    var selectedSource by remember(game.id, profile?.updatedAtMillis) { mutableStateOf(profile?.source ?: StatSource.MANUAL) }
    var rankExpanded by remember { mutableStateOf(false) }

    // OCR state
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
            onScanScreenshot(uri)
        }
    }

    LaunchedEffect(ocrState) {
        if (ocrState is UiState.Success && snapshot.settings.ocrAutoFillEnabled) {
            val res = ocrState.data
            res.totalMatches?.let { matchesText = it.toString() }
            res.wins?.let { winsText = it.toString() }
            res.winRatePercent?.let { winRateText = it.toString() }
            res.kdRatio?.let { kdText = it.toString() }
            res.headshotPercent?.let { hsText = it.toString() }
            res.avgDamage?.let { dmgText = it.toString() }
            res.accuracyPercent?.let { accText = it.toString() }
            res.detectedRank?.let { rankTier = it }
            res.detectedLevel?.let { levelText = it.toString() }
            selectedSource = StatSource.OCR_EXTRACTED
        }
    }

    // Match log inputs
    var matchLabel by remember { mutableStateOf("Ranked Match") }
    var matchKills by remember { mutableStateOf("6") }
    var matchDeaths by remember { mutableStateOf("2") }
    var matchDamage by remember { mutableStateOf("1180") }
    var matchHs by remember { mutableStateOf("28") }
    var matchAcc by remember { mutableStateOf("26") }
    var matchWon by remember { mutableStateOf(true) }
    var matchPlacement by remember { mutableStateOf("1") }
    var csvImportText by remember { mutableStateOf("") }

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
                title = "My Statistics • ${game.shortName}",
                subtitle = "Enter manually, extract via ML Kit OCR, or log match history."
            )
            if (profile != null) SourceBadge(source = profile.source)
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                Triple(0, "Manual Entry", Icons.Filled.EditNote),
                Triple(1, "Screenshot OCR", Icons.Filled.DocumentScanner),
                Triple(2, "Player ID / API", Icons.Filled.Public),
                Triple(3, "Match History", Icons.Filled.History)
            )
            tabs.forEach { (idx, label, icon) ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(label) },
                    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("stats_tab_$idx"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyan.copy(alpha = 0.2f),
                        selectedLabelColor = CyberCyan
                    )
                )
            }
        }

        when (selectedTab) {
            0 -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
                    if (game.id == "other") {
                        OutlinedTextField(
                            value = customGameName,
                            onValueChange = { customGameName = it },
                            label = { Text("Custom Game Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = rankExpanded,
                            onExpandedChange = { rankExpanded = !rankExpanded },
                            modifier = Modifier.weight(1.4f)
                        ) {
                            OutlinedTextField(
                                value = rankTier,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Current Rank") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = rankExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = rankExpanded,
                                onDismissRequest = { rankExpanded = false }
                            ) {
                                game.defaultRankTiers.forEach { tier ->
                                    DropdownMenuItem(
                                        text = { Text(tier) },
                                        onClick = {
                                            rankTier = tier
                                            rankExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = levelText,
                            onValueChange = { levelText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Level") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberInputField("Total Matches", matchesText, { matchesText = it }, Modifier.weight(1f), "input_matches")
                        NumberInputField("Wins", winsText, { winsText = it }, Modifier.weight(1f), "input_wins")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberInputField("Win Rate %", winRateText, { winRateText = it }, Modifier.weight(1f), "input_winrate")
                        NumberInputField("K/D Ratio", kdText, { kdText = it }, Modifier.weight(1f), "input_kd")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (game.supportsHeadshot) {
                            NumberInputField("Headshot %", hsText, { hsText = it }, Modifier.weight(1f), "input_headshot")
                        }
                        NumberInputField(game.secondaryCombatMetricLabel, dmgText, { dmgText = it }, Modifier.weight(1f), "input_damage")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberInputField("Accuracy %", accText, { accText = it }, Modifier.weight(1f), "input_accuracy")
                        NumberInputField("Survival %", survivalText, { survivalText = it }, Modifier.weight(1f), "input_survival")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    NumberInputField("Teamplay Score (0–100)", teamText, { teamText = it }, Modifier.fillMaxWidth(), "input_teamplay")

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val totalM = matchesText.toIntOrNull() ?: 0
                            val w = winsText.toIntOrNull() ?: 0
                            val wr = winRateText.toDoubleOrNull()
                                ?: if (totalM > 0 && w > 0) (w.toDouble() / totalM.toDouble()) * 100.0 else 0.0
                            onSaveStats(
                                game.id,
                                customGameName,
                                playerTagId,
                                apiNote,
                                rankTier,
                                levelText.toIntOrNull() ?: 1,
                                totalM,
                                w,
                                wr,
                                kdText.toDoubleOrNull() ?: 0.0,
                                if (game.supportsHeadshot) (hsText.toDoubleOrNull() ?: 0.0) else 0.0,
                                dmgText.toDoubleOrNull() ?: 0.0,
                                accText.toDoubleOrNull() ?: 0.0,
                                survivalText.toDoubleOrNull() ?: 60.0,
                                teamText.toDoubleOrNull() ?: 75.0,
                                selectedSource
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_stats_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save ${selectedSource.label} Stats", fontWeight = FontWeight.Bold)
                    }
                }
            }

            1 -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
                    SectionHeader(
                        title = "ML Kit Screenshot OCR Scanner",
                        subtitle = "Pick a career/stats screenshot using the zero-permission Android Photo Picker. Extracted metrics populate your editor with an OCR badge."
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ocr_pick_image_button")
                    ) {
                        Icon(Icons.Filled.ImageSearch, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Select Screenshot & Scan OCR", fontWeight = FontWeight.Bold)
                    }

                    if (pickedImageUri != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AsyncImage(
                            model = pickedImageUri,
                            contentDescription = "Selected stats screenshot",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    when (ocrState) {
                        is UiState.Loading -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = CyberCyan)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Running ML Kit text recognition...", color = TextSecondary)
                            }
                        }
                        is UiState.Success -> {
                            val res = ocrState.data
                            Text(
                                text = "Extracted ${res.matchedFieldsCount} stat fields!",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldGain,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Matches: ${res.totalMatches ?: "-"} | WR: ${res.winRatePercent ?: "-"}% | K/D: ${res.kdRatio ?: "-"} | HS: ${res.headshotPercent ?: "-"}% | DMG: ${res.avgDamage ?: "-"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { selectedTab = 0 },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                            ) {
                                Text("Review & Save in Editor")
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Raw OCR Text:\n${res.rawText.take(360)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        is UiState.Error -> {
                            Text(ocrState.message, color = CrimsonAlert)
                        }
                        UiState.Idle -> {
                            Text(
                                text = "Tip: Crop or upload the full career overview screen showing Matches, Wins, K/D, Headshot %, and Damage labels clearly.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            2 -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                    SectionHeader(
                        title = "Player ID & Official API Status",
                        subtitle = game.apiSupportLevel.badgeText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = game.apiSupportLevel.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmberGold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = playerTagId,
                        onValueChange = { playerTagId = it },
                        label = { Text(game.playerIdHint) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_id_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (game.apiSupportLevel == ApiSupportLevel.IDENTITY_API) {
                        Button(
                            onClick = { onVerifyMinecraftId(playerTagId) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGain, contentColor = ObsidianVoid),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Verify Official Mojang Profile", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        when (apiLookupState) {
                            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            is UiState.Success -> {
                                apiNote = apiLookupState.data
                                Text(apiLookupState.data, color = EmeraldGain, style = MaterialTheme.typography.bodyMedium)
                            }
                            is UiState.Error -> Text(apiLookupState.message, color = CrimsonAlert, style = MaterialTheme.typography.bodyMedium)
                            UiState.Idle -> Unit
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedButton(
                        onClick = {
                            onSaveStats(
                                game.id,
                                customGameName,
                                playerTagId,
                                apiNote,
                                rankTier,
                                levelText.toIntOrNull() ?: 1,
                                matchesText.toIntOrNull() ?: 0,
                                winsText.toIntOrNull() ?: 0,
                                winRateText.toDoubleOrNull() ?: 0.0,
                                kdText.toDoubleOrNull() ?: 0.0,
                                hsText.toDoubleOrNull() ?: 0.0,
                                dmgText.toDoubleOrNull() ?: 0.0,
                                accText.toDoubleOrNull() ?: 0.0,
                                survivalText.toDoubleOrNull() ?: 60.0,
                                teamText.toDoubleOrNull() ?: 75.0,
                                if (apiNote.isNotBlank()) StatSource.API_SOURCED else selectedSource
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Player ID to ${game.shortName} Profile")
                    }
                }
            }

            3 -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
                    SectionHeader("Log Individual Match", "Feeds Performance History, Consistency & Trend diagnostics.")
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = matchLabel,
                        onValueChange = { matchLabel = it },
                        label = { Text("Match / Mode Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberInputField("Kills", matchKills, { matchKills = it }, Modifier.weight(1f))
                        NumberInputField("Deaths", matchDeaths, { matchDeaths = it }, Modifier.weight(1f))
                        NumberInputField("Damage", matchDamage, { matchDamage = it }, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberInputField("HS %", matchHs, { matchHs = it }, Modifier.weight(1f))
                        NumberInputField("Acc %", matchAcc, { matchAcc = it }, Modifier.weight(1f))
                        NumberInputField("Place #", matchPlacement, { matchPlacement = it }, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Victory / Booyah / Win?", color = TextPrimary)
                        Switch(checked = matchWon, onCheckedChange = { matchWon = it })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onAddMatchLog(
                                matchLabel,
                                matchKills.toIntOrNull() ?: 0,
                                matchDeaths.toIntOrNull() ?: 1,
                                matchDamage.toIntOrNull() ?: 0,
                                matchHs.toDoubleOrNull() ?: 0.0,
                                matchAcc.toDoubleOrNull() ?: 0.0,
                                matchWon,
                                matchPlacement.toIntOrNull() ?: 1
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Log Match Record", fontWeight = FontWeight.Bold)
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                    SectionHeader(
                        title = "Batch Match History Import (CSV)",
                        subtitle = "Paste lines: Label,Kills,Deaths,Damage,HS%,Acc%,Win/Loss,Placement"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = csvImportText,
                        onValueChange = { csvImportText = it },
                        placeholder = { Text("BR Squad #1,9,2,1540,34,28,win,1\nBR Squad #2,5,3,890,22,24,loss,4") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            onImportMatchesCsv(csvImportText)
                            csvImportText = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Import Match Rows")
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    tag: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = { next ->
            onValueChange(next.filter { it.isDigit() || it == '.' })
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier.then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    )
}
