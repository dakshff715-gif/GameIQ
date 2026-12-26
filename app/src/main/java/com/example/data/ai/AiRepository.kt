package com.example.data.ai

import com.example.domain.model.AiAnalysisReport
import com.example.domain.model.CoachChatMessage
import com.example.domain.model.GameCatalogItem
import com.example.domain.model.GameStatProfile
import com.example.domain.model.MatchPerformanceRecord

interface AiRepository {
    val isUsingPlaceholderPreview: Boolean

    suspend fun generateAnalysisReport(
        game: GameCatalogItem,
        profile: GameStatProfile,
        matches: List<MatchPerformanceRecord>,
        coachingIntensity: String
    ): Result<AiAnalysisReport>

    suspend fun sendCoachReply(
        game: GameCatalogItem,
        profile: GameStatProfile,
        matches: List<MatchPerformanceRecord>,
        history: List<CoachChatMessage>,
        userMessage: String
    ): Result<String>
}
