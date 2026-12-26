package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        GameProfile::class,
        MatchHistory::class,
        PerformanceMetrics::class,
        TrainingTaskEntity::class,
        ReactionRecordEntity::class,
        CoachMessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class GameIQDatabase : RoomDatabase() {
    abstract fun userAccountDao(): UserAccountDao
    abstract fun gameProfileDao(): GameProfileDao
    abstract fun matchHistoryDao(): MatchHistoryDao
    abstract fun performanceMetricsDao(): PerformanceMetricsDao
    abstract fun trainingTaskDao(): TrainingTaskDao
    abstract fun reactionRecordDao(): ReactionRecordDao
    abstract fun coachMessageDao(): CoachMessageDao

    companion object {
        @Volatile
        private var INSTANCE: GameIQDatabase? = null

        fun getInstance(context: Context): GameIQDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameIQDatabase::class.java,
                    "gameiq_esports.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun createInMemory(context: Context): GameIQDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                GameIQDatabase::class.java
            )
                .allowMainThreadQueries()
                .build()
        }
    }
}
