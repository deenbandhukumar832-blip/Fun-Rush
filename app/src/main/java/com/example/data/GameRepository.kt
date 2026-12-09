package com.example.data

import com.example.model.GameCatalog
import com.example.model.GraphicsQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: GameDao) {

    val profile: Flow<PlayerProfileEntity> = dao.observeProfile().map { it ?: PlayerProfileEntity() }
    val unlockedCharacterIds: Flow<Set<String>> = dao.observeUnlockedCharacters().map { list ->
        list.map { it.characterId }.toSet()
    }
    val missions: Flow<List<MissionEntity>> = dao.observeMissions()
    val achievements: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val friends: Flow<List<FriendEntity>> = dao.observeFriends()
    val leaderboard: Flow<List<LeaderboardEntity>> = dao.observeLeaderboard()

    suspend fun ensureSeeded() {
        val existing = dao.getProfileOnce()
        if (existing != null) return

        val starterProfile = PlayerProfileEntity()
        dao.upsertProfile(starterProfile)

        // Starter 4 characters unlocked for free
        GameCatalog.allCharacters.filter { it.unlockCost == 0 }.forEach { ch ->
            dao.unlockCharacter(UnlockedCharacterEntity(ch.id))
        }

        dao.upsertMissions(
            listOf(
                MissionEntity("d1", "Daily Sprinter", "Complete 3 races in any mode", false, 3, 0, 120, 80),
                MissionEntity("d2", "Qualifier Dash", "Qualify in 2 knockout rounds", false, 2, 0, 150, 100),
                MissionEntity("d3", "Practice Makes Pro", "Finish 1 Offline Practice run", false, 1, 0, 90, 60),
                MissionEntity("w1", "Weekly Champion", "Win 3 full matches or tournaments", true, 3, 0, 450, 320),
                MissionEntity("w2", "Obstacle Master", "Complete 12 total races this week", true, 12, 0, 380, 260)
            )
        )

        dao.upsertAchievements(
            listOf(
                AchievementEntity("a1", "First Rush", "Finish your very first obstacle race", 1, 0, 100),
                AchievementEntity("a2", "Crown Collector", "Earn 5 championship crowns", 5, 0, 400),
                AchievementEntity("a3", "Squad Leader", "Play 10 total matches", 10, 0, 300),
                AchievementEntity("a4", "Skin Collector", "Unlock 8 different cartoon racers", 8, 4, 350)
            )
        )

        dao.insertFriends(
            listOf(
                FriendEntity("f1", "ZoomyFox", 14, 18, "char_09", true),
                FriendEntity("f2", "CandyHopper", 11, 12, "char_03", true),
                FriendEntity("f3", "AstroBot", 19, 27, "char_08", false),
                FriendEntity("f4", "FrostyCub", 8, 6, "char_06", true)
            )
        )

        dao.upsertLeaderboard(
            listOf(
                LeaderboardEntity("lb_self", starterProfile.username, starterProfile.crowns, starterProfile.wins, starterProfile.level, starterProfile.selectedCharacterId, isSelf = true),
                LeaderboardEntity("lb_1", "GrandNova", 42, 42, 26, "char_30"),
                LeaderboardEntity("lb_2", "TurboPanda", 35, 35, 22, "char_23"),
                LeaderboardEntity("lb_3", "AstroBot", 27, 27, 19, "char_08"),
                LeaderboardEntity("lb_4", "ZoomyFox", 18, 18, 14, "char_09"),
                LeaderboardEntity("lb_5", "CandyHopper", 12, 12, 11, "char_03"),
                LeaderboardEntity("lb_6", "PixelKnight", 9, 9, 9, "char_13"),
                LeaderboardEntity("lb_7", "FrostyCub", 6, 6, 8, "char_06")
            )
        )
    }

    suspend fun updateUsername(rawName: String) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        val safeName = GameCatalog.sanitizeUsername(rawName)
        val updated = current.copy(username = safeName)
        dao.upsertProfile(updated)
        syncSelfLeaderboard(updated)
    }

    suspend fun selectCharacter(characterId: String) {
        val current = dao.getProfileOnce() ?: return
        val updated = current.copy(selectedCharacterId = characterId)
        dao.upsertProfile(updated)
        syncSelfLeaderboard(updated)
    }

    suspend fun selectEmote(emoteId: String) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(selectedEmoteId = emoteId))
    }

    suspend fun purchaseCharacter(characterId: String, cost: Int): Boolean {
        val current = dao.getProfileOnce() ?: return false
        if (current.coins < cost) return false
        dao.unlockCharacter(UnlockedCharacterEntity(characterId))
        val updated = current.copy(coins = current.coins - cost, selectedCharacterId = characterId)
        dao.upsertProfile(updated)
        syncSelfLeaderboard(updated)

        val achievements = dao.getAchievementsOnce().map { ach ->
            if (ach.id == "a4" && !ach.unlocked) {
                val next = ach.currentCount + 1
                ach.copy(currentCount = next, unlocked = next >= ach.targetCount)
            } else ach
        }
        dao.upsertAchievements(achievements)
        return true
    }

    suspend fun updateSettings(
        quality: GraphicsQuality,
        lobbyMusic: Boolean,
        gameplayMusic: Boolean,
        sfx: Boolean,
        musicVolume: Float,
        sfxVolume: Float,
        masterMuted: Boolean
    ) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(
            current.copy(
                graphicsQuality = quality.name,
                musicEnabled = lobbyMusic || gameplayMusic,
                lobbyMusicEnabled = lobbyMusic,
                gameplayMusicEnabled = gameplayMusic,
                sfxEnabled = sfx,
                musicVolume = musicVolume.coerceIn(0f, 1f),
                sfxVolume = sfxVolume.coerceIn(0f, 1f),
                masterMuted = masterMuted
            )
        )
    }

    suspend fun toggleMute() {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(masterMuted = !current.masterMuted))
    }

    suspend fun recordMatchResult(
        wonMatch: Boolean,
        qualifiedRounds: Int,
        isPractice: Boolean,
        earnedCoins: Int,
        earnedXp: Int
    ) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        val totalXp = current.xp + earnedXp
        val newLevel = 1 + (totalXp / 250)
        val updated = current.copy(
            coins = current.coins + earnedCoins,
            xp = totalXp,
            level = newLevel,
            crowns = current.crowns + if (wonMatch && !isPractice) 1 else 0,
            wins = current.wins + if (wonMatch && !isPractice) 1 else 0,
            racesPlayed = current.racesPlayed + 1,
            seasonXp = current.seasonXp + earnedXp
        )
        dao.upsertProfile(updated)
        syncSelfLeaderboard(updated)

        val updatedMissions = dao.getMissionsOnce().map { m ->
            val inc = when (m.id) {
                "d1", "w2" -> 1
                "d2" -> qualifiedRounds.coerceAtLeast(0)
                "d3" -> if (isPractice) 1 else 0
                "w1" -> if (wonMatch && !isPractice) 1 else 0
                else -> 0
            }
            if (inc > 0 && !m.claimed) {
                m.copy(currentCount = (m.currentCount + inc).coerceAtMost(m.targetCount))
            } else m
        }
        dao.upsertMissions(updatedMissions)

        val updatedAch = dao.getAchievementsOnce().map { a ->
            val next = when (a.id) {
                "a1" -> updated.racesPlayed.coerceAtMost(a.targetCount)
                "a2" -> updated.crowns.coerceAtMost(a.targetCount)
                "a3" -> updated.racesPlayed.coerceAtMost(a.targetCount)
                else -> a.currentCount
            }
            a.copy(currentCount = next, unlocked = a.unlocked || next >= a.targetCount)
        }
        dao.upsertAchievements(updatedAch)
    }

    suspend fun claimMission(missionId: String) {
        val missions = dao.getMissionsOnce()
        val target = missions.firstOrNull { it.id == missionId } ?: return
        if (target.claimed || target.currentCount < target.targetCount) return

        val current = dao.getProfileOnce() ?: return
        val totalXp = current.xp + target.rewardXp
        val updated = current.copy(
            coins = current.coins + target.rewardCoins,
            xp = totalXp,
            level = 1 + (totalXp / 250),
            seasonXp = current.seasonXp + target.rewardXp
        )
        dao.upsertProfile(updated)
        syncSelfLeaderboard(updated)
        dao.upsertMissions(missions.map { if (it.id == missionId) it.copy(claimed = true) else it })
    }

    suspend fun addFriend(rawName: String) {
        val clean = GameCatalog.sanitizeUsername(rawName)
        val entry = FriendEntity(
            id = "f_${System.currentTimeMillis()}",
            name = clean,
            level = (3..15).random(),
            crowns = (1..12).random(),
            characterId = GameCatalog.allCharacters.random().id,
            isOnline = true
        )
        dao.upsertFriend(entry)
    }

    suspend fun toggleBlockFriend(friend: FriendEntity) {
        dao.upsertFriend(friend.copy(isBlocked = !friend.isBlocked))
    }

    suspend fun reportFriend(friend: FriendEntity) {
        dao.upsertFriend(friend.copy(isReported = true, isBlocked = true))
    }

    private suspend fun syncSelfLeaderboard(profile: PlayerProfileEntity) {
        dao.upsertLeaderboardEntry(
            LeaderboardEntity(
                id = "lb_self",
                playerName = profile.username,
                crowns = profile.crowns,
                wins = profile.wins,
                level = profile.level,
                characterId = profile.selectedCharacterId,
                isSelf = true
            )
        )
    }
}
