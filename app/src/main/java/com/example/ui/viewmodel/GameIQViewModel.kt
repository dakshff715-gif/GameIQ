package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.GameIQRepository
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
import com.example.domain.model.UiState
import com.example.domain.model.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GameIQUiSnapshot(
    val user: UserProfile? = null,
    val selectedGame: GameCatalogItem = GameCatalog.games.first(),
    val allGameProfiles: List<GameStatProfile> = emptyList(),
    val activeProfile: GameStatProfile? = null,
    val matches: List<MatchPerformanceRecord> = emptyList(),
    val allUserMatches: List<MatchPerformanceRecord> = emptyList(),
    val trainingTasks: List<TrainingTask> = emptyList(),
    val reactionBenchmarks: List<ReactionBenchmark> = emptyList(),
    val coachMessages: List<CoachChatMessage> = emptyList(),
    val dashboardMetrics: DashboardMetrics = DashboardMetrics(),
    val settings: AppSettings = AppSettings()
)

@OptIn(ExperimentalCoroutinesApi::class)
class GameIQViewModel(
    private val repository: GameIQRepository,
    private val userId: String
) : ViewModel() {

    val isUsingPlaceholderAi: Boolean get() = repository.isUsingPlaceholderAi

    private val selectedGameFlow: StateFlow<GameCatalogItem> = repository.selectedGameIdFlow
        .combine(MutableStateFlow(Unit)) { id, _ -> GameCatalog.findById(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), GameCatalog.games.first())

    private val activeProfileFlow = selectedGameFlow.flatMapLatest { game ->
        repository.observeGameProfile(userId, game.id)
    }

    private val activeMatchesFlow = selectedGameFlow.flatMapLatest { game ->
        repository.observeMatches(userId, game.id)
    }

    private val activeTrainingFlow = selectedGameFlow.flatMapLatest { game ->
        repository.ensureTrainingPlanForGame(userId, game)
        repository.observeTrainingTasks(userId, game.id)
    }

    private val activeChatFlow = selectedGameFlow.flatMapLatest { game ->
        repository.observeCoachMessages(userId, game.id)
    }

    private val activeMetricsFlow = selectedGameFlow.flatMapLatest { game ->
        repository.observeLatestMetrics(userId, game.id)
    }

    private val primaryDataFlow = combine(
        repository.observeUser(userId),
        selectedGameFlow,
        repository.observeGameProfiles(userId),
        activeProfileFlow,
        activeMatchesFlow
    ) { user, game, allProfiles, activeProfile, matches ->
        PrimarySlice(user, game, allProfiles, activeProfile, matches)
    }

    private val secondaryDataFlow = combine(
        repository.observeAllMatches(userId),
        activeTrainingFlow,
        repository.observeReactionBenchmarks(userId),
        activeChatFlow,
        repository.appSettingsFlow
    ) { allMatches, tasks, reactions, chat, settings ->
        SecondarySlice(allMatches, tasks, reactions, chat, settings)
    }

    val uiSnapshot: StateFlow<GameIQUiSnapshot> = combine(primaryDataFlow, secondaryDataFlow, activeMetricsFlow) { p, s, persistedMetrics ->
        val metrics = persistedMetrics ?: repository.computeDashboardMetrics(p.activeProfile, p.matches)
        GameIQUiSnapshot(
            user = p.user,
            selectedGame = p.game,
            allGameProfiles = p.allProfiles,
            activeProfile = p.activeProfile,
            matches = p.matches,
            allUserMatches = s.allMatches,
            trainingTasks = s.tasks,
            reactionBenchmarks = s.reactions,
            coachMessages = s.chat,
            dashboardMetrics = metrics,
            settings = s.settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = GameIQUiSnapshot()
    )

    private val _analysisState = MutableStateFlow<UiState<AiAnalysisReport>>(UiState.Idle)
    val analysisState: StateFlow<UiState<AiAnalysisReport>> = _analysisState.asStateFlow()

    private val _ocrState = MutableStateFlow<UiState<OcrExtractionResult>>(UiState.Idle)
    val ocrState: StateFlow<UiState<OcrExtractionResult>> = _ocrState.asStateFlow()

    private val _apiLookupState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val apiLookupState: StateFlow<UiState<String>> = _apiLookupState.asStateFlow()

    private val _isCoachSending = MutableStateFlow(false)
    val isCoachSending: StateFlow<Boolean> = _isCoachSending.asStateFlow()

    private val _feedbackBanner = MutableStateFlow<String?>(null)
    val feedbackBanner: StateFlow<String?> = _feedbackBanner.asStateFlow()

    fun clearFeedbackBanner() {
        _feedbackBanner.value = null
    }

    fun selectGame(gameId: String) {
        viewModelScope.launch {
            repository.setSelectedGame(gameId)
            _analysisState.value = UiState.Idle
            _ocrState.value = UiState.Idle
            _apiLookupState.value = UiState.Idle
        }
    }

    fun saveGameStats(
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
    ) {
        viewModelScope.launch {
            val profile = GameStatProfile(
                userId = userId,
                gameId = gameId,
                customGameName = customGameName,
                playerTagId = playerTagId,
                apiVerificationNote = apiNote,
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
                source = source
            )
            repository.saveGameProfile(profile).fold(
                onSuccess = {
                    _feedbackBanner.value = "Saved ${source.label} stats for ${GameCatalog.findById(gameId).shortName}."
                },
                onFailure = { e ->
                    _feedbackBanner.value = e.message ?: "Failed to save stats."
                }
            )
        }
    }

    fun scanScreenshot(uri: Uri) {
        viewModelScope.launch {
            _ocrState.value = UiState.Loading
            val game = uiSnapshot.value.selectedGame
            val result = repository.scanScreenshotForStats(uri, game)
            _ocrState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Failed to process screenshot OCR.") }
            )
        }
    }

    fun resetOcrState() {
        _ocrState.value = UiState.Idle
    }

    fun verifyMinecraftId(username: String) {
        viewModelScope.launch {
            _apiLookupState.value = UiState.Loading
            val result = repository.verifyMinecraftPlayerId(username)
            _apiLookupState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Verification failed.") }
            )
        }
    }

    fun resetApiLookup() {
        _apiLookupState.value = UiState.Idle
    }

    fun addMatchLog(
        matchLabel: String,
        kills: Int,
        deaths: Int,
        damage: Int,
        headshotPercent: Double,
        accuracyPercent: Double,
        won: Boolean,
        placement: Int
    ) {
        viewModelScope.launch {
            val snap = uiSnapshot.value
            val record = MatchPerformanceRecord(
                userId = userId,
                gameId = snap.selectedGame.id,
                matchLabel = matchLabel,
                kills = kills,
                deaths = deaths,
                damage = damage,
                headshotPercent = headshotPercent,
                accuracyPercent = accuracyPercent,
                won = won,
                placement = placement,
                rankAtMatch = snap.activeProfile?.rankTier ?: snap.selectedGame.defaultRankTiers.first(),
                performanceScore = 0,
                source = StatSource.MANUAL
            )
            repository.addMatchRecord(record).fold(
                onSuccess = { _feedbackBanner.value = "Match added to Performance History." },
                onFailure = { _feedbackBanner.value = it.message ?: "Failed to log match." }
            )
        }
    }

    fun importMatchesCsv(csvText: String) {
        viewModelScope.launch {
            val snap = uiSnapshot.value
            val rank = snap.activeProfile?.rankTier ?: snap.selectedGame.defaultRankTiers.first()
            repository.importMatchCsvLines(userId, snap.selectedGame.id, rank, csvText).fold(
                onSuccess = { count -> _feedbackBanner.value = "Imported $count matches into history." },
                onFailure = { e -> _feedbackBanner.value = e.message ?: "Import failed." }
            )
        }
    }

    fun deleteMatch(matchId: Long) {
        viewModelScope.launch {
            repository.deleteMatch(matchId, userId)
        }
    }

    fun runAiAnalysis() {
        viewModelScope.launch {
            val snap = uiSnapshot.value
            val profile = snap.activeProfile ?: GameStatProfile(userId = userId, gameId = snap.selectedGame.id)
            _analysisState.value = UiState.Loading
            val res = repository.generateAiAnalysis(
                game = snap.selectedGame,
                profile = profile,
                matches = snap.matches,
                coachingIntensity = snap.settings.coachingIntensity
            )
            _analysisState.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Analysis unavailable.") }
            )
        }
    }

    fun sendCoachMessage(message: String) {
        viewModelScope.launch {
            val snap = uiSnapshot.value
            val profile = snap.activeProfile ?: GameStatProfile(userId = userId, gameId = snap.selectedGame.id)
            _isCoachSending.value = true
            val res = repository.sendCoachMessage(
                userId = userId,
                game = snap.selectedGame,
                profile = profile,
                matches = snap.matches,
                history = snap.coachMessages,
                userMessage = message
            )
            res.onFailure { e ->
                _feedbackBanner.value = e.message ?: "Failed to send message."
            }
            _isCoachSending.value = false
        }
    }

    fun clearCoachChat() {
        viewModelScope.launch {
            repository.clearCoachChat(userId, uiSnapshot.value.selectedGame.id)
        }
    }

    fun toggleTrainingTask(taskId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleTrainingTask(taskId, userId, completed)
        }
    }

    fun saveReactionTime(reactionMs: Long) {
        viewModelScope.launch {
            repository.saveReactionBenchmark(userId, reactionMs)
        }
    }

    fun updateProfile(username: String, role: String, bio: String) {
        viewModelScope.launch {
            repository.updateUserProfile(userId, username, role, bio).fold(
                onSuccess = { _feedbackBanner.value = "Player profile updated." },
                onFailure = { e -> _feedbackBanner.value = e.message ?: "Failed to update profile." }
            )
        }
    }

    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            repository.updateSettings(settings)
            _feedbackBanner.value = "Settings saved."
        }
    }

    fun loadSampleDemoStats() {
        viewModelScope.launch {
            repository.seedSampleProfileForCurrentGame(userId, uiSnapshot.value.selectedGame)
            _feedbackBanner.value = "Sample esports baseline loaded for ${uiSnapshot.value.selectedGame.shortName}."
        }
    }

    fun clearAllGameData() {
        viewModelScope.launch {
            repository.clearAllUserGameData(userId)
            _analysisState.value = UiState.Idle
            _feedbackBanner.value = "Cleared all local game profiles & match logs."
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    private data class PrimarySlice(
        val user: UserProfile?,
        val game: GameCatalogItem,
        val allProfiles: List<GameStatProfile>,
        val activeProfile: GameStatProfile?,
        val matches: List<MatchPerformanceRecord>
    )

    private data class SecondarySlice(
        val allMatches: List<MatchPerformanceRecord>,
        val tasks: List<TrainingTask>,
        val reactions: List<ReactionBenchmark>,
        val chat: List<CoachChatMessage>,
        val settings: AppSettings
    )
}
