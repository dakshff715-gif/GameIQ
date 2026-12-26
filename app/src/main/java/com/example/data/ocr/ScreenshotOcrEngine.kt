package com.example.data.ocr

import android.content.Context
import android.net.Uri
import com.example.domain.model.GameCatalogItem
import com.example.domain.model.OcrExtractionResult
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class ScreenshotOcrEngine(private val context: Context) {

    suspend fun extractStatsFromUri(
        uri: Uri,
        game: GameCatalogItem
    ): Result<OcrExtractionResult> {
        return try {
            val image = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val rawText = suspendCancellableCoroutine { continuation ->
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        continuation.resume(visionText.text)
                    }
                    .addOnFailureListener { exception ->
                        continuation.resumeWithException(exception)
                    }
            }
            recognizer.close()
            Result.success(parseGamingStats(rawText, game))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    internal fun parseGamingStats(
        rawText: String,
        game: GameCatalogItem
    ): OcrExtractionResult {
        val normalized = rawText.replace("\r", "\n")
        val lines = normalized.lines().map { it.trim() }.filter { it.isNotEmpty() }

        fun findDoubleAfterKeywords(keywords: List<String>, maxVal: Double = 100000.0): Double? {
            for (i in lines.indices) {
                val lineLower = lines[i].lowercase()
                if (keywords.any { kw -> lineLower.contains(kw) }) {
                    val sameLineMatch = Regex("""(\d+(?:[.,]\d+)?)""").find(lines[i].replace(",", ""))
                    if (sameLineMatch != null) {
                        val parsed = sameLineMatch.groupValues[1].toDoubleOrNull()
                        if (parsed != null && parsed in 0.0..maxVal) return parsed
                    }
                    if (i + 1 < lines.size) {
                        val nextLineMatch = Regex("""(\d+(?:[.,]\d+)?)""").find(lines[i + 1].replace(",", ""))
                        if (nextLineMatch != null) {
                            val parsed = nextLineMatch.groupValues[1].toDoubleOrNull()
                            if (parsed != null && parsed in 0.0..maxVal) return parsed
                        }
                    }
                }
            }
            return null
        }

        fun findIntAfterKeywords(keywords: List<String>, maxVal: Int = 1000000): Int? {
            return findDoubleAfterKeywords(keywords, maxVal.toDouble())?.toInt()
        }

        val matches = findIntAfterKeywords(listOf("matches", "played", "games", "battles", "rounds"))
        val wins = findIntAfterKeywords(listOf("wins", "booyah", "chicken", "victory", "victories"))
        val winRate = findDoubleAfterKeywords(listOf("win rate", "win%", "win ratio", "booyah rate", "3-star"), 100.0)
            ?: if (matches != null && matches > 0 && wins != null && wins <= matches) {
                ((wins.toDouble() / matches.toDouble()) * 100.0)
            } else null

        val kd = findDoubleAfterKeywords(listOf("k/d", "kda", "f/d", "kd ratio", "kill/death"), 99.0)
        val headshot = findDoubleAfterKeywords(listOf("headshot", "hs%", "hs rate", "head shot"), 100.0)
        val avgDamage = findDoubleAfterKeywords(listOf("avg damage", "average damage", "damage/match", "adr", "damage"), 50000.0)
        val accuracy = findDoubleAfterKeywords(listOf("accuracy", "acc%", "hit rate"), 100.0)
        val level = findIntAfterKeywords(listOf("level", "lvl", "lv.", "town hall", "th"), 500)

        val lowerFull = normalized.lowercase()
        val detectedRank = game.defaultRankTiers.lastOrNull { tier ->
            lowerFull.contains(tier.lowercase())
        }

        val count = listOfNotNull(
            matches,
            wins,
            winRate,
            kd,
            headshot,
            avgDamage,
            accuracy,
            detectedRank,
            level
        ).size

        return OcrExtractionResult(
            rawText = rawText,
            totalMatches = matches,
            wins = wins,
            winRatePercent = winRate?.let { kotlin.math.round(it * 10.0) / 10.0 },
            kdRatio = kd?.let { kotlin.math.round(it * 100.0) / 100.0 },
            headshotPercent = headshot?.let { kotlin.math.round(it * 10.0) / 10.0 },
            avgDamage = avgDamage?.let { kotlin.math.round(it * 10.0) / 10.0 },
            accuracyPercent = accuracy?.let { kotlin.math.round(it * 10.0) / 10.0 },
            detectedRank = detectedRank,
            detectedLevel = level,
            matchedFieldsCount = count
        )
    }
}
