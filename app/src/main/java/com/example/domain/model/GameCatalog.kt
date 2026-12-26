package com.example.domain.model

import androidx.compose.ui.graphics.Color

enum class GameCategory(val label: String) {
    BATTLE_ROYALE("Battle Royale"),
    TACTICAL_SHOOTER("Tactical Shooter"),
    FPS_MOBILE("Mobile FPS"),
    SANDBOX("Sandbox & PvP"),
    STRATEGY("Base Strategy"),
    CUSTOM("Custom Game")
}

enum class ApiSupportLevel(val badgeText: String, val explanation: String) {
    IDENTITY_API(
        badgeText = "Public Identity API",
        explanation = "Mojang public API verifies real Minecraft Java usernames & UUIDs. Gameplay match stats must be entered manually or via screenshot OCR."
    ),
    PUBLISHER_KEY_REQUIRED(
        badgeText = "Publisher Key Required",
        explanation = "Official stats APIs require publisher developer keys/OAuth. Save your Player ID here and import stats via Manual Entry or Screenshot OCR."
    ),
    MANUAL_AND_OCR_ONLY(
        badgeText = "Manual & OCR Sync",
        explanation = "No public gameplay stats API exists for this title. Import stats via Manual Entry, Match Log Import, or Screenshot OCR."
    )
}

data class GameCatalogItem(
    val id: String,
    val displayName: String,
    val shortName: String,
    val category: GameCategory,
    val accentColor: Color,
    val supportsHeadshot: Boolean,
    val supportsDamage: Boolean,
    val supportsAccuracy: Boolean,
    val defaultRankTiers: List<String>,
    val primaryCombatMetricLabel: String,
    val secondaryCombatMetricLabel: String,
    val apiSupportLevel: ApiSupportLevel,
    val playerIdHint: String
)

object GameCatalog {
    val games: List<GameCatalogItem> = listOf(
        GameCatalogItem(
            id = "free_fire",
            displayName = "Free Fire / Free Fire MAX",
            shortName = "Free Fire",
            category = GameCategory.BATTLE_ROYALE,
            accentColor = Color(0xFFFF6B35),
            supportsHeadshot = true,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Bronze", "Silver", "Gold", "Platinum", "Diamond", "Heroic", "Master", "Grandmaster"),
            primaryCombatMetricLabel = "Headshot %",
            secondaryCombatMetricLabel = "Avg Damage",
            apiSupportLevel = ApiSupportLevel.MANUAL_AND_OCR_ONLY,
            playerIdHint = "FF UID (e.g. 1948275610)"
        ),
        GameCatalogItem(
            id = "bgmi",
            displayName = "BGMI",
            shortName = "BGMI",
            category = GameCategory.BATTLE_ROYALE,
            accentColor = Color(0xFFF59E0B),
            supportsHeadshot = true,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Bronze", "Silver", "Gold", "Platinum", "Diamond", "Crown", "Ace", "Ace Master", "Ace Dominator", "Conqueror"),
            primaryCombatMetricLabel = "F/D Ratio",
            secondaryCombatMetricLabel = "Avg Damage",
            apiSupportLevel = ApiSupportLevel.MANUAL_AND_OCR_ONLY,
            playerIdHint = "BGMI Character ID (e.g. 5182930471)"
        ),
        GameCatalogItem(
            id = "pubg_mobile",
            displayName = "PUBG Mobile",
            shortName = "PUBG Mobile",
            category = GameCategory.BATTLE_ROYALE,
            accentColor = Color(0xFFEAB308),
            supportsHeadshot = true,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Bronze", "Silver", "Gold", "Platinum", "Diamond", "Crown", "Ace", "Ace Dominator", "Conqueror"),
            primaryCombatMetricLabel = "K/D Ratio",
            secondaryCombatMetricLabel = "Avg Damage",
            apiSupportLevel = ApiSupportLevel.PUBLISHER_KEY_REQUIRED,
            playerIdHint = "PUBG Player ID"
        ),
        GameCatalogItem(
            id = "cod_mobile",
            displayName = "Call of Duty Mobile",
            shortName = "COD Mobile",
            category = GameCategory.FPS_MOBILE,
            accentColor = Color(0xFF00F5D4),
            supportsHeadshot = true,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Rookie", "Veteran", "Elite", "Pro", "Master", "Grandmaster", "Legendary"),
            primaryCombatMetricLabel = "Accuracy %",
            secondaryCombatMetricLabel = "Avg Score/Match",
            apiSupportLevel = ApiSupportLevel.MANUAL_AND_OCR_ONLY,
            playerIdHint = "CODM UID"
        ),
        GameCatalogItem(
            id = "valorant",
            displayName = "Valorant",
            shortName = "Valorant",
            category = GameCategory.TACTICAL_SHOOTER,
            accentColor = Color(0xFFFF4655),
            supportsHeadshot = true,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Iron", "Bronze", "Silver", "Gold", "Platinum", "Diamond", "Ascendant", "Immortal", "Radiant"),
            primaryCombatMetricLabel = "Headshot %",
            secondaryCombatMetricLabel = "ADR (Avg Damage)",
            apiSupportLevel = ApiSupportLevel.PUBLISHER_KEY_REQUIRED,
            playerIdHint = "Riot ID (Name#TAG)"
        ),
        GameCatalogItem(
            id = "fortnite",
            displayName = "Fortnite",
            shortName = "Fortnite",
            category = GameCategory.BATTLE_ROYALE,
            accentColor = Color(0xFF3B82F6),
            supportsHeadshot = true,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Bronze", "Silver", "Gold", "Platinum", "Diamond", "Elite", "Champion", "Unreal"),
            primaryCombatMetricLabel = "Win Rate %",
            secondaryCombatMetricLabel = "Elims / Match",
            apiSupportLevel = ApiSupportLevel.PUBLISHER_KEY_REQUIRED,
            playerIdHint = "Epic Display Name"
        ),
        GameCatalogItem(
            id = "apex_legends",
            displayName = "Apex Legends",
            shortName = "Apex Legends",
            category = GameCategory.BATTLE_ROYALE,
            accentColor = Color(0xFFEF4444),
            supportsHeadshot = true,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Rookie", "Bronze", "Silver", "Gold", "Platinum", "Diamond", "Master", "Apex Predator"),
            primaryCombatMetricLabel = "Avg Damage",
            secondaryCombatMetricLabel = "K/D Ratio",
            apiSupportLevel = ApiSupportLevel.PUBLISHER_KEY_REQUIRED,
            playerIdHint = "EA / Origin ID"
        ),
        GameCatalogItem(
            id = "minecraft",
            displayName = "Minecraft",
            shortName = "Minecraft",
            category = GameCategory.SANDBOX,
            accentColor = Color(0xFF10B981),
            supportsHeadshot = false,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Novice", "Builder", "PvP Duelist", "Bedwars Pro", "Speedrunner", "Grandmaster"),
            primaryCombatMetricLabel = "PvP K/D",
            secondaryCombatMetricLabel = "Avg Hearts/Dmg",
            apiSupportLevel = ApiSupportLevel.IDENTITY_API,
            playerIdHint = "Java Username (verifiable)"
        ),
        GameCatalogItem(
            id = "clash_of_clans",
            displayName = "Clash of Clans",
            shortName = "Clash of Clans",
            category = GameCategory.STRATEGY,
            accentColor = Color(0xFFA855F7),
            supportsHeadshot = false,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Gold League", "Crystal", "Master", "Champion", "Titan", "Legend League"),
            primaryCombatMetricLabel = "3-Star Rate %",
            secondaryCombatMetricLabel = "Avg Destruction %",
            apiSupportLevel = ApiSupportLevel.PUBLISHER_KEY_REQUIRED,
            playerIdHint = "Player Tag (#XXXXXX)"
        ),
        GameCatalogItem(
            id = "other",
            displayName = "Other Games",
            shortName = "Custom Game",
            category = GameCategory.CUSTOM,
            accentColor = Color(0xFFEC4899),
            supportsHeadshot = true,
            supportsDamage = true,
            supportsAccuracy = true,
            defaultRankTiers = listOf("Unranked", "Bronze", "Silver", "Gold", "Platinum", "Diamond", "Master", "Pro"),
            primaryCombatMetricLabel = "Win Rate %",
            secondaryCombatMetricLabel = "Efficiency Score",
            apiSupportLevel = ApiSupportLevel.MANUAL_AND_OCR_ONLY,
            playerIdHint = "In-Game Player ID / Tag"
        )
    )

    fun findById(id: String): GameCatalogItem =
        games.firstOrNull { it.id == id } ?: games.first()
}
