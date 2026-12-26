package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.CoachMessageEntity
import com.example.data.local.GameIQDatabase
import com.example.data.local.GameProfile
import com.example.data.local.MatchHistory
import com.example.data.local.PerformanceMetrics
import com.example.data.local.ReactionRecordEntity
import com.example.data.local.SecurityUtil
import com.example.data.local.TrainingTaskEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.UserPreferencesStore
import com.example.data.network.OfficialGameLookupClient
import com.example.data.ocr.ScreenshotOcrEngine
import com.example.domain.model.AiAnalysisReport
import com.example.domain.model.AppSettings
import com.example.domain.model.CoachChatMessage
import com.example.domain.model.DashboardMetrics
import com.example.domain.model.GameCatalog
import com.example.domain.model.GameCatalogItem
import com.example.domain.model.GameStatProfile
import com.example.domain.model.MatchPerformanceRecord
import com.example.domain.model.OcrExtractionResult
import com.example.domain.model.ReactionBenchmark
import com.example.domain.model.StatSource
import com.example.domain.model.TrainingTask
import com.example.domain.model.TrendDirection
import com.example.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.math.roundToInt

class GameIQRepository(
    context: Context,
    private val aiRepository: AiRepository = PlaceholderAiRepository(),
    private val db: GameIQDatabase = GameIQDatabase.getInstance(context.applicationContext)
) {
    private val appContext = context.applicationContext
    private val prefs = UserPreferencesStore(appContext)
    private val ocrEngine = ScreenshotOcrEngine(appContext)

    private val userDao = db.userAccountDao()
    private val profileDao = db.gameProfileDao()
    private val matchDao = db.matchHistoryDao()
    private val metricsDao = db.performanceMetricsDao()
    private val trainingDao = db.trainingTaskDao()
    private val reactionDao = db.reactionRecordDao()
    private val chatDao = db.coachMessageDao()

    val activeUserIdFlow: Flow<String?> = prefs.activeUserIdFlow
    val selectedGameIdFlow: Flow<String> = prefs.selectedGameIdFlow
    val appSettingsFlow: Flow<AppSettings> = prefs.appSettingsFlow
    val isUsingPlaceholderAi: Boolean get() = aiRepository.isUsingPlaceholderPreview

    // --- Authentication (Local Room + Salted SHA-256 + DataStore Session) ---

    suspend fun registerUser(username: String, email: String, password: String): Result<UserProfile> {
        val cleanName = username.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 3) return Result.failure(IllegalArgumentException("Gamer tag must be at least 3 characters."))
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))

        if (userDao.findByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }

        val salt = SecurityUtil.generateSalt()
        val hash = SecurityUtil.hashPassword(password, salt)
        val userId = UUID.randomUUID().toString()
        val entity = UserAccountEntity(
            id = userId,
            username = cleanName,
            email = cleanEmail,
            passwordHash = hash,
            passwordSalt = salt
        )
        userDao.insertUser(entity)
        prefs.setActiveUserId(userId)
        return Result.success(entity.toDomain())
    }

    suspend fun loginUser(email: String, password: String): Result<UserProfile> {
        val cleanEmail = email.trim().lowercase()
        val existing = userDao.findByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No local account found for $cleanEmail."))
        if (!SecurityUtil.verifyPassword(password, existing.passwordSalt, existing.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password."))
        }
        prefs.setActiveUserId(existing.id)
        return Result.success(existing.toDomain())
    }

    suspend fun logout() {
        prefs.setActiveUserId(null)
    }

    fun observeUser(userId: String): Flow<UserProfile?> =
        userDao.observeUser(userId).map { it?.toDomain() }

    suspend fun updateUserProfile(userId: String, username: String, favoriteRole: String, bio: String): Result<Unit> {
        val current = userDao.getUser(userId) ?: return Result.failure(IllegalStateException("User not found."))
        if (username.trim().length < 3) return Result.failure(IllegalArgumentException("Username must be at least 3 characters."))
        userDao.updateUser(
            current.copy(
                username = username.trim(),
                favoriteRole = favoriteRole.trim().ifBlank { "Flex / Fragger" },
                bio = bio.trim()
            )
        )
        return Result.success(Unit)
    }

    // --- Game Selection & Profiles ---

    suspend fun setSelectedGame(gameId: String) {
        prefs.setSelectedGameId(gameId)
    }

    fun observeGameProfiles(userId: String): Flow<List<GameStatProfile>> =
        profileDao.observeProfilesForUser(userId).map { list -> list.map { it.toDomain() } }

    fun observeGameProfile(userId: String, gameId: String): Flow<GameStatProfile?> =
        profileDao.observeProfile(userId, gameId).map { it?.toDomain() }

    suspend fun saveGameProfile(profile: GameStatProfile): Result<Unit> {
        return try {
            val existing = profileDao.getProfile(profile.userId, profile.gameId)
            val entity = GameProfile(
                id = existing?.id ?: 0L,
                userId = profile.userId,
                gameId = profile.gameId,
                customGameName = profile.customGameName.trim(),
                playerTagId = profile.playerTagId.trim(),
                apiVerificationNote = profile.apiVerificationNote.trim(),
                rankTier = profile.rankTier,
                level = profile.level.coerceAtLeast(1),
                totalMatches = profile.totalMatches.coerceAtLeast(0),
                wins = profile.wins.coerceIn(0, profile.totalMatches.coerceAtLeast(0)),
                winRatePercent = profile.winRatePercent.coerceIn(0.0, 100.0),
                kdRatio = profile.kdRatio.coerceAtLeast(0.0),
                headshotPercent = profile.headshotPercent.coerceIn(0.0, 100.0),
                avgDamage = profile.avgDamage.coerceAtLeast(0.0),
                accuracyPercent = profile.accuracyPercent.coerceIn(0.0, 100.0),
                survivalRatePercent = profile.survivalRatePercent.coerceIn(0.0, 100.0),
                teamPlayScore = profile.teamPlayScore.coerceIn(0.0, 100.0),
                source = profile.source.name,
                updatedAtMillis = System.currentTimeMillis()
            )
            profileDao.upsertProfile(entity)
            refreshAndSaveMetricsSnapshot(profile.userId, profile.gameId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeLatestMetrics(userId: String, gameId: String): Flow<DashboardMetrics?> =
        metricsDao.observeLatestMetrics(userId, gameId).map { it?.toDomain() }

    fun observeMetricsHistory(userId: String, gameId: String): Flow<List<PerformanceMetrics>> =
        metricsDao.observeMetricsHistory(userId, gameId)

    private suspend fun refreshAndSaveMetricsSnapshot(userId: String, gameId: String) {
        val profile = profileDao.getProfile(userId, gameId)?.toDomain()
        val matches = matchDao.getMatchesList(userId, gameId).map { it.toDomain() }
        val computed = computeDashboardMetrics(profile, matches)
        metricsDao.insertSnapshot(
            PerformanceMetrics(
                userId = userId,
                gameId = gameId,
                overallScore = computed.overallScore,
                combatScore = computed.combatScore,
                accuracyScore = computed.accuracyScore,
                survivalScore = computed.survivalScore,
                consistencyScore = computed.consistencyScore,
                teamplayScore = computed.teamplayScore,
                gameIqIndex = computed.gameIqIndex,
                improvementScore = computed.improvementScore,
                trendDirection = computed.trendDirection.name,
                bestKills = computed.bestKills,
                bestKd = computed.bestKd,
                peakDamage = computed.peakDamage,
                peakHeadshot = computed.peakHeadshot,
                bestWinStreak = computed.bestWinStreak,
                rankAtSnapshot = profile?.rankTier ?: "Unranked"
            )
        )
    }

    // --- Official Identity Verification (Minecraft Mojang API) ---

    suspend fun verifyMinecraftPlayerId(username: String): Result<String> {
        val clean = username.trim()
        if (clean.isBlank()) return Result.failure(IllegalArgumentException("Enter a Minecraft Java username."))
        return try {
            val response = OfficialGameLookupClient.mojangApi.getProfile(clean)
            Result.success("Verified Mojang UUID: ${response.id} (${response.name})")
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not verify Mojang profile: ${e.localizedMessage ?: "Network or username error"}"))
        }
    }

    // --- OCR Screenshot Scanning ---

    suspend fun scanScreenshotForStats(uri: Uri, game: GameCatalogItem): Result<OcrExtractionResult> {
        return ocrEngine.extractStatsFromUri(uri, game)
    }

    // --- Match History ---

    fun observeMatches(userId: String, gameId: String): Flow<List<MatchPerformanceRecord>> =
        matchDao.observeMatches(userId, gameId).map { list -> list.map { it.toDomain() } }

    fun observeAllMatches(userId: String): Flow<List<MatchPerformanceRecord>> =
        matchDao.observeAllMatchesForUser(userId).map { list -> list.map { it.toDomain() } }

    suspend fun addMatchRecord(record: MatchPerformanceRecord): Result<Unit> {
        return try {
            val score = computeMatchScore(
                kills = record.kills,
                deaths = record.deaths,
                damage = record.damage,
                headshotPercent = record.headshotPercent,
                won = record.won
            )
            matchDao.insertMatch(
                MatchHistory(
                    userId = record.userId,
                    gameId = record.gameId,
                    matchLabel = record.matchLabel.ifBlank { "Ranked Match" },
                    kills = record.kills.coerceAtLeast(0),
                    deaths = record.deaths.coerceAtLeast(0),
                    damage = record.damage.coerceAtLeast(0),
                    headshotPercent = record.headshotPercent.coerceIn(0.0, 100.0),
                    accuracyPercent = record.accuracyPercent.coerceIn(0.0, 100.0),
                    won = record.won,
                    placement = record.placement.coerceAtLeast(1),
                    rankAtMatch = record.rankAtMatch.ifBlank { "Ranked" },
                    performanceScore = score,
                    source = record.source.name,
                    playedAtMillis = record.playedAtMillis
                )
            )
            refreshAndSaveMetricsSnapshot(record.userId, record.gameId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importMatchCsvLines(
        userId: String,
        gameId: String,
        rankTier: String,
        rawCsv: String
    ): Result<Int> {
        val lines = rawCsv.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.lowercase().startsWith("label") }
        if (lines.isEmpty()) return Result.failure(IllegalArgumentException("Paste at least one match row (e.g. Match1,8,2,1450,32,26,win,1)."))

        val parsed = mutableListOf<MatchHistory>()
        val now = System.currentTimeMillis()
        lines.forEachIndexed { idx, line ->
            val parts = line.split(",").map { it.trim() }
            if (parts.size >= 4) {
                val label = parts[0].ifBlank { "Imported #${idx + 1}" }
                val kills = parts.getOrNull(1)?.toIntOrNull() ?: 0
                val deaths = parts.getOrNull(2)?.toIntOrNull() ?: 1
                val dmg = parts.getOrNull(3)?.toIntOrNull() ?: 0
                val hs = parts.getOrNull(4)?.toDoubleOrNull() ?: 20.0
                val acc = parts.getOrNull(5)?.toDoubleOrNull() ?: 22.0
                val won = parts.getOrNull(6)?.lowercase()?.let { it == "win" || it == "true" || it == "1" || it == "w" } ?: false
                val placement = parts.getOrNull(7)?.toIntOrNull() ?: if (won) 1 else 8
                val score = computeMatchScore(kills, deaths, dmg, hs, won)
                parsed.add(
                    MatchHistory(
                        userId = userId,
                        gameId = gameId,
                        matchLabel = label,
                        kills = kills.coerceAtLeast(0),
                        deaths = deaths.coerceAtLeast(0),
                        damage = dmg.coerceAtLeast(0),
                        headshotPercent = hs.coerceIn(0.0, 100.0),
                        accuracyPercent = acc.coerceIn(0.0, 100.0),
                        won = won,
                        placement = placement.coerceAtLeast(1),
                        rankAtMatch = rankTier,
                        performanceScore = score,
                        source = StatSource.MANUAL.name,
                        playedAtMillis = now - (idx * 3600_000L)
                    )
                )
            }
        }
        if (parsed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Could not parse rows. Format: Label,Kills,Deaths,Damage,HS%,Acc%,Win/Loss,Placement"))
        }
        matchDao.insertMatches(parsed)
        refreshAndSaveMetricsSnapshot(userId, gameId)
        return Result.success(parsed.size)
    }

    suspend fun deleteMatch(matchId: Long, userId: String) {
        matchDao.deleteMatch(matchId, userId)
    }

    // --- Training Center & Reaction Benchmarks ---

    fun observeTrainingTasks(userId: String, gameId: String): Flow<List<TrainingTask>> =
        trainingDao.observeTasks(userId, gameId).map { list -> list.map { it.toDomain() } }

    suspend fun ensureTrainingPlanForGame(userId: String, game: GameCatalogItem) {
        if (trainingDao.countTasks(userId, game.id) == 0) {
            trainingDao.insertTasks(buildDefaultTrainingPlan(userId, game))
        }
    }

    suspend fun toggleTrainingTask(taskId: Long, userId: String, completed: Boolean) {
        trainingDao.setTaskCompleted(taskId, userId, completed)
    }

    fun observeReactionBenchmarks(userId: String): Flow<List<ReactionBenchmark>> =
        reactionDao.observeRecords(userId).map { list ->
            list.map { ReactionBenchmark(it.id, it.userId, it.reactionMs, it.recordedAtMillis) }
        }

    suspend fun saveReactionBenchmark(userId: String, reactionMs: Long) {
        reactionDao.insertRecord(ReactionRecordEntity(userId = userId, reactionMs = reactionMs))
    }

    // --- AI Analysis & Coach Chat ---

    suspend fun generateAiAnalysis(
        game: GameCatalogItem,
        profile: GameStatProfile,
        matches: List<MatchPerformanceRecord>,
        coachingIntensity: String
    ): Result<AiAnalysisReport> {
        return aiRepository.generateAnalysisReport(game, profile, matches, coachingIntensity)
    }

    fun observeCoachMessages(userId: String, gameId: String): Flow<List<CoachChatMessage>> =
        chatDao.observeMessages(userId, gameId).map { list -> list.map { it.toDomain() } }

    suspend fun sendCoachMessage(
        userId: String,
        game: GameCatalogItem,
        profile: GameStatProfile,
        matches: List<MatchPerformanceRecord>,
        history: List<CoachChatMessage>,
        userMessage: String
    ): Result<Unit> {
        val trimmed = userMessage.trim()
        if (trimmed.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty."))

        chatDao.insertMessage(
            CoachMessageEntity(
                userId = userId,
                gameId = game.id,
                isFromUser = true,
                message = trimmed
            )
        )

        val replyResult = aiRepository.sendCoachReply(game, profile, matches, history, trimmed)
        return replyResult.fold(
            onSuccess = { reply ->
                chatDao.insertMessage(
                    CoachMessageEntity(
                        userId = userId,
                        gameId = game.id,
                        isFromUser = false,
                        message = reply
                    )
                )
                Result.success(Unit)
            },
            onFailure = { error -> Result.failure(error) }
        )
    }

    suspend fun clearCoachChat(userId: String, gameId: String) {
        chatDao.clearConversation(userId, gameId)
    }

    // --- Settings & Explicit Demo Seeding ---

    suspend fun updateSettings(settings: AppSettings) {
        prefs.updateSettings(settings)
    }

    suspend fun clearAllUserGameData(userId: String) {
        profileDao.deleteAllForUser(userId)
        matchDao.deleteAllForUser(userId)
        metricsDao.deleteAllForUser(userId)
        trainingDao.deleteAllForUser(userId)
        reactionDao.deleteAllForUser(userId)
        chatDao.deleteAllForUser(userId)
    }

    suspend fun seedSampleProfileForCurrentGame(userId: String, game: GameCatalogItem) {
        val sampleRank = game.defaultRankTiers.getOrElse((game.defaultRankTiers.size * 0.65).toInt()) { "Diamond" }
        val profile = GameStatProfile(
            userId = userId,
            gameId = game.id,
            rankTier = sampleRank,
            level = 64,
            totalMatches = 248,
            wins = 71,
            winRatePercent = 28.6,
            kdRatio = 2.45,
            headshotPercent = if (game.supportsHeadshot) 34.2 else 0.0,
            avgDamage = 842.0,
            accuracyPercent = 29.4,
            survivalRatePercent = 66.5,
            teamPlayScore = 79.0,
            source = StatSource.MANUAL
        )
        saveGameProfile(profile)

        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val sampleMatches = listOf(
            Triple("Squad Ranked #10", 9 to 2, 1620 to true),
            Triple("Squad Ranked #9", 7 to 3, 1280 to false),
            Triple("Squad Ranked #8", 11 to 1, 1890 to true),
            Triple("Solo/Duo #7", 5 to 2, 910 to false),
            Triple("Ranked Clash #6", 8 to 2, 1410 to true),
            Triple("Ranked Clash #5", 4 to 3, 760 to false),
            Triple("Tournament Scrim #4", 6 to 2, 1150 to false),
            Triple("Ranked Match #3", 7 to 2, 1340 to true)
        ).mapIndexed { index, (label, kdPair, dmgWin) ->
            val kills = kdPair.first
            val deaths = kdPair.second
            val dmg = dmgWin.first
            val won = dmgWin.second
            val hs = if (game.supportsHeadshot) (26.0 + (index % 4) * 3.5) else 0.0
            val acc = 24.5 + (index % 3) * 2.8
            MatchHistory(
                userId = userId,
                gameId = game.id,
                matchLabel = label,
                kills = kills,
                deaths = deaths,
                damage = dmg,
                headshotPercent = hs,
                accuracyPercent = acc,
                won = won,
                placement = if (won) 1 else (index % 5) + 2,
                rankAtMatch = sampleRank,
                performanceScore = computeMatchScore(kills, deaths, dmg, hs, won),
                source = StatSource.MANUAL.name,
                playedAtMillis = now - (index * dayMs)
            )
        }
        matchDao.insertMatches(sampleMatches)
        refreshAndSaveMetricsSnapshot(userId, game.id)
    }

    // --- Metrics Computation ---

    fun computeDashboardMetrics(
        profile: GameStatProfile?,
        matches: List<MatchPerformanceRecord>
    ): DashboardMetrics {
        if (profile == null || (!profile.hasStats && matches.isEmpty())) {
            return DashboardMetrics()
        }
        val combat = ((profile.kdRatio / 4.0) * 60.0 + (profile.avgDamage / 1500.0) * 40.0).coerceIn(10.0, 99.0).roundToInt()
        val accuracy = ((profile.accuracyPercent * 1.8) + (profile.headshotPercent * 0.9)).coerceIn(15.0, 99.0).roundToInt()
        val survival = (profile.survivalRatePercent * 0.65 + profile.winRatePercent * 0.9).coerceIn(15.0, 99.0).roundToInt()
        val teamplay = profile.teamPlayScore.coerceIn(15.0, 99.0).roundToInt()

        val consistency = if (matches.size >= 3) {
            val recent = matches.take(6).map { it.performanceScore }
            val spread = (recent.maxOrNull() ?: 0) - (recent.minOrNull() ?: 0)
            (95 - spread).coerceIn(30, 98)
        } else 72

        val overall = ((combat * 0.28) + (accuracy * 0.22) + (survival * 0.22) + (consistency * 0.14) + (teamplay * 0.14)).roundToInt().coerceIn(1, 99)

        val trend = if (matches.size >= 4) {
            val recentAvg = matches.take(2).map { it.performanceScore }.average()
            val olderAvg = matches.drop(2).take(4).map { it.performanceScore }.average()
            when {
                recentAvg - olderAvg >= 4.0 -> TrendDirection.IMPROVING
                olderAvg - recentAvg >= 4.0 -> TrendDirection.DECLINING
                else -> TrendDirection.CONSISTENT
            }
        } else TrendDirection.CONSISTENT

        val improvementScore = when (trend) {
            TrendDirection.IMPROVING -> 84
            TrendDirection.CONSISTENT -> 68
            TrendDirection.DECLINING -> 46
        }

        var currentStreak = 0
        var bestStreak = 0
        matches.sortedBy { it.playedAtMillis }.forEach { m ->
            if (m.won) {
                currentStreak++
                if (currentStreak > bestStreak) bestStreak = currentStreak
            } else {
                currentStreak = 0
            }
        }

        return DashboardMetrics(
            overallScore = overall,
            combatScore = combat,
            accuracyScore = accuracy,
            survivalScore = survival,
            consistencyScore = consistency,
            teamplayScore = teamplay,
            gameIqIndex = ((overall + consistency) / 2),
            improvementScore = improvementScore,
            trendDirection = trend,
            bestKills = matches.maxOfOrNull { it.kills } ?: 0,
            bestKd = matches.maxOfOrNull { it.kills.toDouble() / it.deaths.coerceAtLeast(1) } ?: profile.kdRatio,
            peakDamage = matches.maxOfOrNull { it.damage } ?: profile.avgDamage.toInt(),
            peakHeadshot = matches.maxOfOrNull { it.headshotPercent } ?: profile.headshotPercent,
            bestWinStreak = bestStreak.coerceAtLeast(if (profile.wins > 0) 1 else 0)
        )
    }

    private fun computeMatchScore(
        kills: Int,
        deaths: Int,
        damage: Int,
        headshotPercent: Double,
        won: Boolean
    ): Int {
        val kdPart = (kills.toDouble() / deaths.coerceAtLeast(1)) * 14.0
        val dmgPart = (damage / 45.0)
        val hsPart = headshotPercent * 0.35
        val winBonus = if (won) 18.0 else 0.0
        return (28.0 + kdPart + dmgPart + hsPart + winBonus).roundToInt().coerceIn(20, 100)
    }

    private fun buildDefaultTrainingPlan(userId: String, game: GameCatalogItem): List<TrainingTaskEntity> {
        val specificDrillTitle = when (game.id) {
            "free_fire" -> "Drag-Headshot & Gloo Wall Fast Deploy"
            "bgmi", "pubg_mobile" -> "4x Gyroscope Spray & Jiggle Cover"
            "cod_mobile" -> "Slide-Cancel ADS Snap & Hardpoint Hold"
            "valorant" -> "Counter-Strafe One-Tap & Crosshair Line"
            "clash_of_clans" -> "Two-Side Funnel & Spell Timing Drill"
            "minecraft" -> "W-Tap Reach Control & Hotbar Clutch"
            else -> "${game.shortName} Precision & Angle Reset"
        }

        return listOf(
            TrainingTaskEntity(0, userId, game.id, "Daily Aim Warmup: Head-Level Tracking", "Daily Aim", 10, 1, "Track moving targets at 15m–30m for 10 mins keeping reticle at upper-collar height."),
            TrainingTaskEntity(0, userId, game.id, "Reaction Speed Calibration (Target <240ms)", "Reaction Time", 5, 1, "Run 5 consecutive Reaction-Time trials in the Training Arena above."),
            TrainingTaskEntity(0, userId, game.id, specificDrillTitle, "Game Routine", 15, 2, "Focused mechanical drill built around ${game.displayName} combat tempo."),
            TrainingTaskEntity(0, userId, game.id, "Recoil & Burst Reset Challenge", "Accuracy", 12, 3, "Fire 3–5 round bursts and reset crosshair cleanly between target switches."),
            TrainingTaskEntity(0, userId, game.id, "Strafe-Peek & Cover Discipline", "Movement", 12, 4, "Practice 1-step-to-cover peeks without over-exposing into crossfires."),
            TrainingTaskEntity(0, userId, game.id, "Close-Range Micro-Flick & Tracking", "Accuracy", 15, 5, "High-speed CQC target switching at 5m–10m."),
            TrainingTaskEntity(0, userId, game.id, "Early Zone Rotation & Endgame Utility", "7-Day Plan", 20, 6, "Review zone timings and hold final-circle utility for high-leverage fights."),
            TrainingTaskEntity(0, userId, game.id, "Day 7 Benchmark Match Audit", "7-Day Plan", 25, 7, "Play 3 focused ranked matches and log results to measure weekly delta.")
        )
    }

    // --- Mappers ---

    private fun UserAccountEntity.toDomain() = UserProfile(
        id = id,
        username = username,
        email = email,
        favoriteRole = favoriteRole,
        bio = bio,
        createdAtMillis = createdAtMillis
    )

    private fun GameProfile.toDomain() = GameStatProfile(
        id = id,
        userId = userId,
        gameId = gameId,
        customGameName = customGameName,
        playerTagId = playerTagId,
        apiVerificationNote = apiVerificationNote,
        rankTier = rankTier,
        level = level,
        totalMatches = totalMatches,
        wins = wins,
        winRatePercent = winRatePercent,
        kdRatio = kdRatio,
        headshotPercent = headshotPercent,
        avgDamage = avgDamage,
        accuracyPercent = accuracyPercent,
        survivalRatePercent = survivalRatePercent,
        teamPlayScore = teamPlayScore,
        source = StatSource.entries.firstOrNull { it.name == source } ?: StatSource.MANUAL,
        updatedAtMillis = updatedAtMillis
    )

    private fun MatchHistory.toDomain() = MatchPerformanceRecord(
        id = id,
        userId = userId,
        gameId = gameId,
        matchLabel = matchLabel,
        kills = kills,
        deaths = deaths,
        damage = damage,
        headshotPercent = headshotPercent,
        accuracyPercent = accuracyPercent,
        won = won,
        placement = placement,
        rankAtMatch = rankAtMatch,
        performanceScore = performanceScore,
        source = StatSource.entries.firstOrNull { it.name == source } ?: StatSource.MANUAL,
        playedAtMillis = playedAtMillis
    )

    private fun TrainingTaskEntity.toDomain() = TrainingTask(
        id = id,
        userId = userId,
        gameId = gameId,
        title = title,
        category = category,
        durationMinutes = durationMinutes,
        dayNumber = dayNumber,
        description = description,
        completed = completed
    )

    private fun CoachMessageEntity.toDomain() = CoachChatMessage(
        id = id,
        userId = userId,
        gameId = gameId,
        isFromUser = isFromUser,
        message = message,
        timestampMillis = timestampMillis
    )

    private fun PerformanceMetrics.toDomain() = DashboardMetrics(
        overallScore = overallScore,
        combatScore = combatScore,
        accuracyScore = accuracyScore,
        survivalScore = survivalScore,
        consistencyScore = consistencyScore,
        teamplayScore = teamplayScore,
        gameIqIndex = gameIqIndex,
        improvementScore = improvementScore,
        trendDirection = TrendDirection.entries.firstOrNull { it.name == trendDirection } ?: TrendDirection.CONSISTENT,
        bestKills = bestKills,
        bestKd = bestKd,
        peakDamage = peakDamage,
        peakHeadshot = peakHeadshot,
        bestWinStreak = bestWinStreak
    )
}
