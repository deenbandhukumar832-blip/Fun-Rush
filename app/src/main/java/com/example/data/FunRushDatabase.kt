package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        UnlockedCharacterEntity::class,
        MissionEntity::class,
        AchievementEntity::class,
        FriendEntity::class,
        LeaderboardEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FunRushDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: FunRushDatabase? = null

        fun getInstance(context: Context): FunRushDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FunRushDatabase::class.java,
                    "fun_rush_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
