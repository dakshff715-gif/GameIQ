package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE id = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE id = :userId LIMIT 1")
    suspend fun getUser(userId: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserAccountEntity)

    @Update
    suspend fun updateUser(user: UserAccountEntity)
}

@Dao
interface GameProfileDao {
    @Query("SELECT * FROM game_profiles WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    fun observeProfilesForUser(userId: String): Flow<List<GameProfile>>

    @Query("SELECT * FROM game_profiles WHERE userId = :userId AND gameId = :gameId LIMIT 1")
    fun observeProfile(userId: String, gameId: String): Flow<GameProfile?>

    @Query("SELECT * FROM game_profiles WHERE userId = :userId AND gameId = :gameId LIMIT 1")
    suspend fun getProfile(userId: String, gameId: String): GameProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: GameProfile): Long

    @Query("DELETE FROM game_profiles WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Dao
interface MatchHistoryDao {
    @Query("SELECT * FROM match_history WHERE userId = :userId AND gameId = :gameId ORDER BY playedAtMillis DESC")
    fun observeMatches(userId: String, gameId: String): Flow<List<MatchHistory>>

    @Query("SELECT * FROM match_history WHERE userId = :userId AND gameId = :gameId ORDER BY playedAtMillis DESC")
    suspend fun getMatchesList(userId: String, gameId: String): List<MatchHistory>

    @Query("SELECT * FROM match_history WHERE userId = :userId ORDER BY playedAtMillis DESC")
    fun observeAllMatchesForUser(userId: String): Flow<List<MatchHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchHistory): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchHistory>)

    @Query("DELETE FROM match_history WHERE id = :matchId AND userId = :userId")
    suspend fun deleteMatch(matchId: Long, userId: String)

    @Query("DELETE FROM match_history WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Dao
interface PerformanceMetricsDao {
    @Query("SELECT * FROM performance_metrics WHERE userId = :userId AND gameId = :gameId ORDER BY recordedAtMillis DESC LIMIT 1")
    fun observeLatestMetrics(userId: String, gameId: String): Flow<PerformanceMetrics?>

    @Query("SELECT * FROM performance_metrics WHERE userId = :userId AND gameId = :gameId ORDER BY recordedAtMillis DESC LIMIT 30")
    fun observeMetricsHistory(userId: String, gameId: String): Flow<List<PerformanceMetrics>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: PerformanceMetrics): Long

    @Query("DELETE FROM performance_metrics WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Dao
interface TrainingTaskDao {
    @Query("SELECT * FROM training_tasks WHERE userId = :userId AND gameId = :gameId ORDER BY dayNumber ASC, id ASC")
    fun observeTasks(userId: String, gameId: String): Flow<List<TrainingTaskEntity>>

    @Query("SELECT COUNT(*) FROM training_tasks WHERE userId = :userId AND gameId = :gameId")
    suspend fun countTasks(userId: String, gameId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TrainingTaskEntity>)

    @Query("UPDATE training_tasks SET completed = :completed WHERE id = :taskId AND userId = :userId")
    suspend fun setTaskCompleted(taskId: Long, userId: String, completed: Boolean)

    @Query("DELETE FROM training_tasks WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Dao
interface ReactionRecordDao {
    @Query("SELECT * FROM reaction_records WHERE userId = :userId ORDER BY recordedAtMillis DESC LIMIT 20")
    fun observeRecords(userId: String): Flow<List<ReactionRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ReactionRecordEntity)

    @Query("DELETE FROM reaction_records WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Dao
interface CoachMessageDao {
    @Query("SELECT * FROM coach_messages WHERE userId = :userId AND gameId = :gameId ORDER BY timestampMillis ASC")
    fun observeMessages(userId: String, gameId: String): Flow<List<CoachMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: CoachMessageEntity)

    @Query("DELETE FROM coach_messages WHERE userId = :userId AND gameId = :gameId")
    suspend fun clearConversation(userId: String, gameId: String)

    @Query("DELETE FROM coach_messages WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}
