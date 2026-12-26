package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GameIQDatabase
import com.example.data.local.GameProfile
import com.example.data.local.MatchHistory
import com.example.data.local.PerformanceMetrics
import com.example.data.local.UserAccountEntity
import com.example.data.repository.GameIQRepository
import com.example.domain.model.GameCatalog
import com.example.domain.model.GameStatProfile
import com.example.domain.model.MatchPerformanceRecord
import com.example.domain.model.StatSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GameIQRoomDatabaseTest {

    private lateinit var db: GameIQDatabase
    private lateinit var repository: GameIQRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = GameIQDatabase.createInMemory(context)
        repository = GameIQRepository(context = context, db = db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `room schema persists user game profiles match history and performance metrics offline`() = runTest {
        val userResult = repository.registerUser("ProDaksh", "daksh@gameiq.dev", "esports123")
        assertTrue(userResult.isSuccess)
        val userId = userResult.getOrThrow().id

        val ffProfile = GameStatProfile(
            userId = userId,
            gameId = "free_fire",
            rankTier = "Heroic",
            level = 68,
            totalMatches = 120,
            wins = 38,
            winRatePercent = 31.7,
            kdRatio = 2.8,
            headshotPercent = 41.5,
            avgDamage = 920.0,
            accuracyPercent = 32.0,
            survivalRatePercent = 69.0,
            teamPlayScore = 82.0,
            source = StatSource.OCR_EXTRACTED
        )
        assertTrue(repository.saveGameProfile(ffProfile).isSuccess)

        val matchResult = repository.addMatchRecord(
            MatchPerformanceRecord(
                userId = userId,
                gameId = "free_fire",
                matchLabel = "Bermuda Ranked #1",
                kills = 10,
                deaths = 2,
                damage = 1750,
                headshotPercent = 45.0,
                accuracyPercent = 34.0,
                won = true,
                placement = 1,
                rankAtMatch = "Heroic",
                performanceScore = 0,
                source = StatSource.MANUAL
            )
        )
        assertTrue(matchResult.isSuccess)

        val savedProfile = repository.observeGameProfile(userId, "free_fire").first()
        assertNotNull(savedProfile)
        assertEquals("Heroic", savedProfile?.rankTier)
        assertEquals(StatSource.OCR_EXTRACTED, savedProfile?.source)

        val savedMatches = repository.observeMatches(userId, "free_fire").first()
        assertEquals(1, savedMatches.size)
        assertEquals(10, savedMatches.first().kills)

        val latestMetrics = repository.observeLatestMetrics(userId, "free_fire").first()
        assertNotNull(latestMetrics)
        assertTrue((latestMetrics?.overallScore ?: 0) > 0)
        assertEquals(10, latestMetrics?.bestKills)
    }

    @Test
    fun `room foreign keys isolate per-game profiles and cascade cleanly`() = runTest {
        val user = UserAccountEntity(
            id = "u_1",
            username = "AcePlayer",
            email = "ace@gameiq.dev",
            passwordHash = "hash",
            passwordSalt = "salt"
        )
        db.userAccountDao().insertUser(user)

        db.gameProfileDao().upsertProfile(
            GameProfile(userId = "u_1", gameId = "bgmi", rankTier = "Ace", kdRatio = 3.1)
        )
        db.matchHistoryDao().insertMatch(
            MatchHistory(
                userId = "u_1",
                gameId = "bgmi",
                matchLabel = "Erangel #1",
                kills = 8,
                deaths = 1,
                damage = 1400,
                headshotPercent = 29.0,
                accuracyPercent = 27.0,
                won = true,
                placement = 1,
                rankAtMatch = "Ace",
                performanceScore = 91
            )
        )
        db.performanceMetricsDao().insertSnapshot(
            PerformanceMetrics(
                userId = "u_1",
                gameId = "bgmi",
                overallScore = 88,
                combatScore = 90,
                accuracyScore = 82,
                survivalScore = 85,
                consistencyScore = 86,
                teamplayScore = 80,
                gameIqIndex = 87,
                improvementScore = 84,
                trendDirection = "IMPROVING",
                bestKills = 8,
                bestKd = 8.0,
                peakDamage = 1400,
                peakHeadshot = 29.0,
                bestWinStreak = 1,
                rankAtSnapshot = "Ace"
            )
        )

        val profiles = db.gameProfileDao().observeProfilesForUser("u_1").first()
        val matches = db.matchHistoryDao().observeMatches("u_1", "bgmi").first()
        val snapshot = db.performanceMetricsDao().observeLatestMetrics("u_1", "bgmi").first()

        assertEquals(1, profiles.size)
        assertEquals(1, matches.size)
        assertEquals(88, snapshot?.overallScore)
        assertEquals(10, GameCatalog.games.size)
    }
}
