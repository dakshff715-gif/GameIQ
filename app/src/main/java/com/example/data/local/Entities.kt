package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserAccountEntity(
    @PrimaryKey val id: String,
    val username: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val favoriteRole: String = "Flex / Fragger",
    val bio: String = "Competitive player focused on mechanical consistency.",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "game_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "gameId"], unique = true)
    ]
)
data class GameProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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
    val source: String = "MANUAL",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "match_history",
    foreignKeys = [
        ForeignKey(
            entity = UserAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "gameId", "playedAtMillis"])
    ]
)
data class MatchHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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
    val source: String = "MANUAL",
    val playedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "performance_metrics",
    foreignKeys = [
        ForeignKey(
            entity = UserAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "gameId", "recordedAtMillis"])
    ]
)
data class PerformanceMetrics(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val gameId: String,
    val overallScore: Int,
    val combatScore: Int,
    val accuracyScore: Int,
    val survivalScore: Int,
    val consistencyScore: Int,
    val teamplayScore: Int,
    val gameIqIndex: Int,
    val improvementScore: Int,
    val trendDirection: String,
    val bestKills: Int,
    val bestKd: Double,
    val peakDamage: Int,
    val peakHeadshot: Double,
    val bestWinStreak: Int,
    val rankAtSnapshot: String,
    val recordedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "training_tasks",
    foreignKeys = [
        ForeignKey(
            entity = UserAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId", "gameId"])]
)
data class TrainingTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val gameId: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val dayNumber: Int,
    val description: String,
    val completed: Boolean = false
)

@Entity(
    tableName = "reaction_records",
    foreignKeys = [
        ForeignKey(
            entity = UserAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class ReactionRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val reactionMs: Long,
    val recordedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "coach_messages",
    foreignKeys = [
        ForeignKey(
            entity = UserAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId", "gameId"])]
)
data class CoachMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val gameId: String,
    val isFromUser: Boolean,
    val message: String,
    val timestampMillis: Long = System.currentTimeMillis()
)
