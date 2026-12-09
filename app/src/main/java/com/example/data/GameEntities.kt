package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "BouncyAce",
    val coins: Int = 350,
    val xp: Int = 120,
    val level: Int = 1,
    val crowns: Int = 0,
    val wins: Int = 0,
    val racesPlayed: Int = 0,
    val selectedCharacterId: String = "char_01",
    val selectedEmoteId: String = "wave",
    val graphicsQuality: String = "MEDIUM",
    val musicEnabled: Boolean = true,
    val lobbyMusicEnabled: Boolean = true,
    val gameplayMusicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.80f,
    val masterMuted: Boolean = false,
    val seasonXp: Int = 100
)

@Entity(tableName = "unlocked_characters")
data class UnlockedCharacterEntity(
    @PrimaryKey val characterId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val isWeekly: Boolean,
    val targetCount: Int,
    val currentCount: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val claimed: Boolean = false
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val currentCount: Int,
    val rewardCoins: Int,
    val unlocked: Boolean = false
)

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey val id: String,
    val name: String,
    val level: Int,
    val crowns: Int,
    val characterId: String,
    val isOnline: Boolean,
    val isBlocked: Boolean = false,
    val isReported: Boolean = false
)

@Entity(tableName = "leaderboard")
data class LeaderboardEntity(
    @PrimaryKey val id: String,
    val playerName: String,
    val crowns: Int,
    val wins: Int,
    val level: Int,
    val characterId: String,
    val isSelf: Boolean = false
)
