package com.example.domain.model

enum class StatSource(val label: String) {
    MANUAL("Manual Entry"),
    OCR_EXTRACTED("OCR Extracted"),
    API_SOURCED("API Verified")
}

enum class TrendDirection(val label: String) {
    IMPROVING("Improving"),
    DECLINING("Declining"),
    CONSISTENT("Consistent")
}

enum class HistoryPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

data class UserProfile(
    val id: String,
    val username: String,
    val email: String,
    val favoriteRole: String = "Flex / Fragger",
    val bio: String = "Competitive player focused on mechanical consistency.",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class GameStatProfile(
    val id: Long = 0L,
    val userId: String,
    val gameId: String,
    val customGameName: String = "",
    val playerTagId: String = "",
    val apiVerificationNote: String = "",
    val rankTier: String = "Gold",
    val level: Int = 1,
    val totalMatches: Int = 0,
    val wins: Int = 0,
    val winRatePercent: Double = 0.0,
    val kdRatio: Double = 0.0,
    val headshotPercent: Double = 0.0,
    val avgDamage: Double = 0.0,
    val accuracyPercent: Double = 0.0,
    val survivalRatePercent: Double = 0.0,
    val teamPlayScore: Double = 70.0,
    val source: StatSource = StatSource.MANUAL,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val hasStats: Boolean
        get() = totalMatches > 0 || kdRatio > 0.0 || winRatePercent > 0.0 || avgDamage > 0.0
}

data class MatchPerformanceRecord(
    val id: Long = 0L,
    val userId: String,
    val gameId: String,
    val matchLabel: String,
    val kills: Int,
    val deaths: Int,
    val damage: Int,
    val headshotPercent: Double,
    val accuracyPercent: Double,
    val won: Boolean,
    val placement: Int,
    val rankAtMatch: String,
    val performanceScore: Int,
    val source: StatSource = StatSource.MANUAL,
    val playedAtMillis: Long = System.currentTimeMillis()
)

data class TrainingTask(
    val id: Long = 0L,
    val userId: String,
    val gameId: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val dayNumber: Int,
    val description: String,
    val completed: Boolean = false
)

data class ReactionBenchmark(
    val id: Long = 0L,
    val userId: String,
    val reactionMs: Long,
    val recordedAtMillis: Long = System.currentTimeMillis()
)

data class CoachChatMessage(
    val id: Long = 0L,
    val userId: String,
    val gameId: String,
    val isFromUser: Boolean,
    val message: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class StructuredRecommendation(
    val title: String,
    val priority: String,
    val category: String,
    val whatIsWrong: String,
    val whyItAffectsPerformance: String,
    val whatToImprove: String,
    val howToPractice: String,
    val howToMeasure: String
)

data class GameSpecificAdviceSection(
    val heading: String,
    val items: List<String>
)

data class AiAnalysisReport(
    val isPlaceholderPreview: Boolean = true,
    val gameDisplayName: String,
    val overallSummary: String,
    val strongAreas: List<String>,
    val weakAreas: List<String>,
    val consistencyAssessment: String,
    val accuracyAssessment: String,
    val combatAssessment: String,
    val survivalAssessment: String,
    val teamAssessment: String,
    val improvementOpportunities: List<String>,
    val recommendations: List<StructuredRecommendation>,
    val gameSpecificSections: List<GameSpecificAdviceSection>,
    val generatedAtMillis: Long = System.currentTimeMillis()
)

data class OcrExtractionResult(
    val rawText: String,
    val totalMatches: Int? = null,
    val wins: Int? = null,
    val winRatePercent: Double? = null,
    val kdRatio: Double? = null,
    val headshotPercent: Double? = null,
    val avgDamage: Double? = null,
    val accuracyPercent: Double? = null,
    val detectedRank: String? = null,
    val detectedLevel: Int? = null,
    val matchedFieldsCount: Int = 0
)

data class DashboardMetrics(
    val overallScore: Int = 0,
    val combatScore: Int = 0,
    val accuracyScore: Int = 0,
    val survivalScore: Int = 0,
    val consistencyScore: Int = 0,
    val teamplayScore: Int = 0,
    val gameIqIndex: Int = 0,
    val improvementScore: Int = 0,
    val trendDirection: TrendDirection = TrendDirection.CONSISTENT,
    val bestKills: Int = 0,
    val bestKd: Double = 0.0,
    val peakDamage: Int = 0,
    val peakHeadshot: Double = 0.0,
    val bestWinStreak: Int = 0
)

data class AppSettings(
    val coachingIntensity: String = "Competitive",
    val ocrAutoFillEnabled: Boolean = true,
    val neonGlowEffects: Boolean = true,
    val dailyTrainingReminderLabel: String = "15–30 min daily drills"
)

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
