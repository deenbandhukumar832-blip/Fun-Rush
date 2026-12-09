package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM unlocked_characters")
    fun observeUnlockedCharacters(): Flow<List<UnlockedCharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockCharacter(entry: UnlockedCharacterEntity)

    @Query("SELECT * FROM missions ORDER BY isWeekly ASC, id ASC")
    fun observeMissions(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM missions")
    suspend fun getMissionsOnce(): List<MissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissions(missions: List<MissionEntity>)

    @Query("SELECT * FROM achievements ORDER BY unlocked DESC, id ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(achievements: List<AchievementEntity>)

    @Query("SELECT * FROM friends ORDER BY isBlocked ASC, isOnline DESC, crowns DESC")
    fun observeFriends(): Flow<List<FriendEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFriend(friend: FriendEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFriends(friends: List<FriendEntity>)

    @Query("SELECT * FROM leaderboard ORDER BY crowns DESC, wins DESC LIMIT 50")
    fun observeLeaderboard(): Flow<List<LeaderboardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboard(entries: List<LeaderboardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardEntry(entry: LeaderboardEntity)
}
