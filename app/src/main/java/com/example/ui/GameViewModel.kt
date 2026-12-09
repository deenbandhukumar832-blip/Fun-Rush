package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.AchievementEntity
import com.example.data.FriendEntity
import com.example.data.FunRushDatabase
import com.example.data.GameRepository
import com.example.data.LeaderboardEntity
import com.example.data.MissionEntity
import com.example.data.PlayerProfileEntity
import com.example.game3d.RaceEngine
import com.example.game3d.RaceHudSnapshot
import com.example.model.CharacterDefinition
import com.example.model.EmoteType
import com.example.model.GameCatalog
import com.example.model.GameMode
import com.example.model.GraphicsQuality
import com.example.model.MapDefinition
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    MAIN_MENU,
    MODE_MAP_SELECT,
    CHARACTERS_SHOP,
    MATCHMAKING,
    GAMEPLAY,
    RESULTS,
    PROFILE_MISSIONS,
    FRIENDS,
    LEADERBOARD,
    SETTINGS
}

data class LobbySlot(
    val name: String,
    val character: CharacterDefinition,
    val isPlayer: Boolean = false
)

data class LobbyUiState(
    val roomCode: String = "FR842K",
    val isHost: Boolean = true,
    val joinedPlayers: List<LobbySlot> = emptyList(),
    val targetPlayers: Int = 32,
    val statusText: String = "Finding racers...",
    val readyToStart: Boolean = false,
    val networkNotice: String = ""
)

data class MatchResultUiState(
    val roundNumber: Int = 1,
    val totalRounds: Int = 3,
    val qualified: Boolean = false,
    val wonMatch: Boolean = false,
    val rank: Int = 1,
    val coinsEarned: Int = 0,
    val xpEarned: Int = 0,
    val mapName: String = "",
    val modeTitle: String = "",
    val canAdvanceRound: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(FunRushDatabase.getInstance(application).gameDao())
    val soundEngine = SoundEngine()

    val raceEngine = RaceEngine(
        soundEngine = soundEngine,
        onHapticBump = { triggerShortVibrate() }
    )

    val profile: StateFlow<PlayerProfileEntity> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfileEntity())

    val unlockedIds: StateFlow<Set<String>> = repository.unlockedCharacterIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), setOf("char_01", "char_02", "char_03", "char_04"))

    val missions: StateFlow<List<MissionEntity>> = repository.missions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val friends: StateFlow<List<FriendEntity>> = repository.friends
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<LeaderboardEntity>> = repository.leaderboard
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedMode = MutableStateFlow(GameMode.SOLO_RACE)
    val selectedMode: StateFlow<GameMode> = _selectedMode.asStateFlow()

    private val _selectedMap = MutableStateFlow(GameCatalog.allMaps.first())
    val selectedMap: StateFlow<MapDefinition> = _selectedMap.asStateFlow()

    private val _lobbyState = MutableStateFlow(LobbyUiState())
    val lobbyState: StateFlow<LobbyUiState> = _lobbyState.asStateFlow()

    private val _raceHud = MutableStateFlow(RaceHudSnapshot())
    val raceHud: StateFlow<RaceHudSnapshot> = _raceHud.asStateFlow()

    private val _matchResult = MutableStateFlow(MatchResultUiState())
    val matchResult: StateFlow<MatchResultUiState> = _matchResult.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val backStack = ArrayList<AppScreen>()
    private var lobbyJob: Job? = null
    private var currentRound = 1
    private var accumulatedQualifiedRounds = 0
    private var roundTransitionHandled = false

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            profile.collect { p ->
                soundEngine.masterMuted = p.masterMuted
                soundEngine.lobbyMusicEnabled = p.lobbyMusicEnabled
                soundEngine.gameplayMusicEnabled = p.gameplayMusicEnabled
                soundEngine.sfxEnabled = p.sfxEnabled
                soundEngine.musicVolume = p.musicVolume
                soundEngine.sfxVolume = p.sfxVolume
                soundEngine.refreshPlaybackSettings()
                if (_currentScreen.value != AppScreen.SPLASH && _currentScreen.value != AppScreen.GAMEPLAY && !p.masterMuted && p.lobbyMusicEnabled) {
                    soundEngine.startLobbyMusic()
                }
            }
        }
        viewModelScope.launch {
            delay(1800)
            if (_currentScreen.value == AppScreen.SPLASH) {
                _currentScreen.value = AppScreen.MAIN_MENU
                soundEngine.startLobbyMusic()
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        soundEngine.playClick()
        if (_currentScreen.value != screen) {
            backStack.add(_currentScreen.value)
            _currentScreen.value = screen
            if (screen != AppScreen.GAMEPLAY) {
                soundEngine.startLobbyMusic()
            }
        }
    }

    fun navigateBack() {
        soundEngine.playClick()
        lobbyJob?.cancel()
        if (_currentScreen.value == AppScreen.GAMEPLAY || _currentScreen.value == AppScreen.RESULTS) {
            backStack.clear()
            _currentScreen.value = AppScreen.MAIN_MENU
            soundEngine.startLobbyMusic()
            return
        }
        if (backStack.isNotEmpty()) {
            _currentScreen.value = backStack.removeAt(backStack.lastIndex)
        } else {
            _currentScreen.value = AppScreen.MAIN_MENU
        }
        soundEngine.startLobbyMusic()
    }

    fun selectMode(mode: GameMode) {
        soundEngine.playClick()
        _selectedMode.value = mode
        if (mode == GameMode.SURVIVAL) {
            _selectedMap.value = GameCatalog.allMaps.first { it.id == "ultimate_final_run" }
        }
    }

    fun selectMap(map: MapDefinition) {
        soundEngine.playClick()
        _selectedMap.value = map
    }

    fun quickPlay() {
        soundEngine.playClick()
        if (_selectedMode.value == GameMode.OFFLINE_PRACTICE) {
            startMatchRound(round = 1)
        } else {
            startMatchmaking()
        }
    }

    fun startMatchmaking(customCode: String? = null) {
        lobbyJob?.cancel()
        val mode = _selectedMode.value
        val target = mode.playerLimit
        val code = customCode?.uppercase()?.take(6)?.ifBlank { generateRoomCode() } ?: generateRoomCode()
        val p = profile.value
        val playerChar = GameCatalog.allCharacters.firstOrNull { it.id == p.selectedCharacterId }
            ?: GameCatalog.allCharacters.first()

        val initial = listOf(LobbySlot(p.username, playerChar, isPlayer = true))
        _lobbyState.value = LobbyUiState(
            roomCode = code,
            isHost = customCode == null,
            joinedPlayers = initial,
            targetPlayers = target,
            statusText = if (mode == GameMode.CUSTOM_ROOM) "Room $code ready • Inviting squad..." else "Searching matchmaking lobby...",
            readyToStart = false
        )
        navigateTo(AppScreen.MATCHMAKING)

        lobbyJob = viewModelScope.launch {
            val bots = GameCatalog.botNames.shuffled()
            val chars = GameCatalog.allCharacters
            var count = 1
            while (count < target) {
                delay(120)
                val addBatch = if (mode == GameMode.CUSTOM_ROOM) 3 else 5
                val nextCount = (count + addBatch).coerceAtMost(target)
                val currentList = _lobbyState.value.joinedPlayers.toMutableList()
                for (i in count until nextCount) {
                    currentList += LobbySlot(
                        name = bots[(i - 1) % bots.size],
                        character = chars[i % chars.size]
                    )
                }
                count = nextCount
                _lobbyState.update {
                    it.copy(
                        joinedPlayers = currentList,
                        statusText = if (count >= target) "All $target Racers Ready!" else "Matching racers ($count/$target)...",
                        readyToStart = count >= target
                    )
                }
            }
            if (mode != GameMode.CUSTOM_ROOM) {
                delay(750)
                startMatchRound(round = 1)
            }
        }
    }

    fun inviteFriendToLobby(friend: FriendEntity) {
        soundEngine.playClick()
        val char = GameCatalog.allCharacters.firstOrNull { it.id == friend.characterId } ?: GameCatalog.allCharacters.first()
        _lobbyState.update { state ->
            if (state.joinedPlayers.any { it.name == friend.name }) state
            else state.copy(
                joinedPlayers = state.joinedPlayers + LobbySlot(friend.name, char),
                statusText = "${friend.name} joined Room ${state.roomCode}!"
            )
        }
        showToast("Invited ${friend.name} to room ${_lobbyState.value.roomCode}")
    }

    fun simulateReconnect() {
        soundEngine.playClick()
        _lobbyState.update { it.copy(networkNotice = "Reconnected to race host!") }
    }

    fun startMatchRound(round: Int) {
        lobbyJob?.cancel()
        currentRound = round
        if (round == 1) accumulatedQualifiedRounds = 0
        roundTransitionHandled = false

        val p = profile.value
        val mode = _selectedMode.value
        val map = if (round == 1) {
            _selectedMap.value
        } else {
            val nextIdx = (_selectedMap.value.index + round - 1) % GameCatalog.allMaps.size
            GameCatalog.allMaps[nextIdx]
        }
        val playerChar = GameCatalog.allCharacters.firstOrNull { it.id == p.selectedCharacterId }
            ?: GameCatalog.allCharacters.first()

        val playerCount = when {
            round == 1 -> mode.playerLimit
            round == 2 -> (mode.playerLimit / 2).coerceAtLeast(8)
            else -> (mode.playerLimit / 4).coerceAtLeast(4)
        }

        raceEngine.startRound(
            map = map,
            gameMode = mode,
            round = round,
            playerName = p.username,
            playerCharacter = playerChar,
            playerCount = playerCount
        )
        _raceHud.value = raceEngine.hudSnapshot
        _currentScreen.value = AppScreen.GAMEPLAY
        soundEngine.startMapMusic(map.musicThemeId, randomizeVariation = p.racesPlayed > 2)
    }

    fun onHudSnapshotTick(snapshot: RaceHudSnapshot) {
        _raceHud.value = snapshot
        if (snapshot.roundFinished && !roundTransitionHandled) {
            roundTransitionHandled = true
            viewModelScope.launch {
                delay(1400)
                finishCurrentRound(snapshot)
            }
        }
    }

    private fun finishCurrentRound(snapshot: RaceHudSnapshot) {
        soundEngine.stopMusic()
        soundEngine.finishClimaxActive = false
        soundEngine.finalRoundBoost = false
        val mode = _selectedMode.value
        val qualified = snapshot.playerQualified || (!snapshot.playerEliminated && snapshot.isSurvival)
        if (qualified) accumulatedQualifiedRounds++

        val canAdvance = qualified && currentRound < mode.roundsCount
        val wonMatch = qualified && currentRound >= mode.roundsCount
        if (!qualified) {
            soundEngine.playDefeat()
        } else {
            soundEngine.playCoin()
        }
        val coins = when {
            wonMatch && mode == GameMode.TOURNAMENT -> 160
            wonMatch -> 110
            qualified -> 55
            else -> 25
        }
        val xp = when {
            wonMatch -> 140
            qualified -> 80
            else -> 35
        }

        if (!canAdvance) {
            viewModelScope.launch {
                repository.recordMatchResult(
                    wonMatch = wonMatch,
                    qualifiedRounds = accumulatedQualifiedRounds,
                    isPractice = mode == GameMode.OFFLINE_PRACTICE,
                    earnedCoins = coins,
                    earnedXp = xp
                )
            }
        }

        _matchResult.value = MatchResultUiState(
            roundNumber = currentRound,
            totalRounds = mode.roundsCount,
            qualified = qualified,
            wonMatch = wonMatch,
            rank = snapshot.playerRank,
            coinsEarned = coins,
            xpEarned = xp,
            mapName = raceEngine.course.map.name,
            modeTitle = mode.title,
            canAdvanceRound = canAdvance
        )
        _currentScreen.value = AppScreen.RESULTS
    }

    fun advanceToNextRound() {
        soundEngine.playClick()
        startMatchRound(currentRound + 1)
    }

    fun triggerSelectedEmote() {
        val emoteId = profile.value.selectedEmoteId
        val emote = EmoteType.entries.firstOrNull { it.id == emoteId } ?: EmoteType.WAVE
        raceEngine.triggerEmote(emote)
    }

    fun selectOrBuyCharacter(character: CharacterDefinition) {
        soundEngine.playClick()
        val unlocked = unlockedIds.value
        if (unlocked.contains(character.id) || character.unlockCost == 0) {
            viewModelScope.launch { repository.selectCharacter(character.id) }
            showToast("Equipped ${character.name}!")
        } else {
            viewModelScope.launch {
                val ok = repository.purchaseCharacter(character.id, character.unlockCost)
                showToast(
                    if (ok) "Unlocked & Equipped ${character.name}!"
                    else "Need ${character.unlockCost - profile.value.coins} more Coins!"
                )
            }
        }
    }

    fun selectEmote(emote: EmoteType) {
        soundEngine.playClick()
        viewModelScope.launch { repository.selectEmote(emote.id) }
        showToast("Emote set to ${emote.symbol} ${emote.label}")
    }

    fun updateUsername(name: String) {
        soundEngine.playClick()
        viewModelScope.launch {
            repository.updateUsername(name)
            showToast("Username updated safely!")
        }
    }

    fun claimMission(missionId: String) {
        soundEngine.playReward()
        viewModelScope.launch {
            repository.claimMission(missionId)
            showToast("Mission reward claimed!")
        }
    }

    fun addFriend(name: String) {
        soundEngine.playClick()
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addFriend(name)
            showToast("Friend added!")
        }
    }

    fun toggleBlockFriend(friend: FriendEntity) {
        soundEngine.playClick()
        viewModelScope.launch { repository.toggleBlockFriend(friend) }
    }

    fun reportFriend(friend: FriendEntity) {
        soundEngine.playClick()
        viewModelScope.launch {
            repository.reportFriend(friend)
            showToast("Player reported and blocked for safety.")
        }
    }

    fun updateSettings(
        quality: GraphicsQuality,
        lobbyMusic: Boolean,
        gameplayMusic: Boolean,
        sfx: Boolean,
        musicVolume: Float,
        sfxVolume: Float,
        masterMuted: Boolean
    ) {
        viewModelScope.launch {
            repository.updateSettings(quality, lobbyMusic, gameplayMusic, sfx, musicVolume, sfxVolume, masterMuted)
        }
    }

    fun toggleMute() {
        viewModelScope.launch {
            repository.toggleMute()
        }
    }

    fun previewTrack(track: com.example.audio.MusicTrackDefinition) {
        soundEngine.previewTrack(track)
    }

    fun dismissToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return "FR" + (1..4).map { chars.random() }.joinToString("")
    }

    private fun triggerShortVibrate() {
        try {
            val ctx = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(40)
                }
            }
        } catch (_: Throwable) {
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.stopMusic()
    }
}
