package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GameCatalog
import com.example.model.GameMode
import com.example.model.GraphicsQuality
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.CharactersAndShopScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MatchmakingScreen
import com.example.ui.screens.ModeAndMapSelectScreen
import com.example.ui.screens.ProfileMissionsScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.FunRushTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Immersive sticky landscape bar behavior for arcade gameplay
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }

        setContent {
            FunRushTheme {
                val vm: GameViewModel = viewModel()
                val screen by vm.currentScreen.collectAsStateWithLifecycle()
                val profile by vm.profile.collectAsStateWithLifecycle()
                val unlockedIds by vm.unlockedIds.collectAsStateWithLifecycle()
                val missions by vm.missions.collectAsStateWithLifecycle()
                val achievements by vm.achievements.collectAsStateWithLifecycle()
                val friends by vm.friends.collectAsStateWithLifecycle()
                val leaderboard by vm.leaderboard.collectAsStateWithLifecycle()
                val selectedMode by vm.selectedMode.collectAsStateWithLifecycle()
                val selectedMap by vm.selectedMap.collectAsStateWithLifecycle()
                val lobbyState by vm.lobbyState.collectAsStateWithLifecycle()
                val raceHud by vm.raceHud.collectAsStateWithLifecycle()
                val matchResult by vm.matchResult.collectAsStateWithLifecycle()
                val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }
                LaunchedEffect(toastMsg) {
                    val msg = toastMsg
                    if (msg != null) {
                        snackbarHostState.showSnackbar(msg)
                        vm.dismissToast()
                    }
                }

                val activeCharacter = remember(profile.selectedCharacterId) {
                    GameCatalog.allCharacters.firstOrNull { it.id == profile.selectedCharacterId }
                        ?: GameCatalog.allCharacters.first()
                }
                val graphicsQuality = remember(profile.graphicsQuality) {
                    GraphicsQuality.entries.firstOrNull { it.name == profile.graphicsQuality }
                        ?: GraphicsQuality.MEDIUM
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        AnimatedContent(targetState = screen, label = "screen_transition") { current ->
                            when (current) {
                                AppScreen.SPLASH -> SplashScreen()
                                AppScreen.MAIN_MENU -> MainMenuScreen(
                                    profile = profile,
                                    selectedCharacter = activeCharacter,
                                    selectedMode = selectedMode,
                                    selectedMap = selectedMap,
                                    onNavigate = vm::navigateTo,
                                    onQuickPlay = vm::quickPlay,
                                    onCreateCustomRoom = {
                                        vm.selectMode(GameMode.CUSTOM_ROOM)
                                        vm.startMatchmaking()
                                    },
                                    onToggleMute = vm::toggleMute
                                )
                                AppScreen.MODE_MAP_SELECT -> ModeAndMapSelectScreen(
                                    selectedMode = selectedMode,
                                    selectedMap = selectedMap,
                                    onSelectMode = vm::selectMode,
                                    onSelectMap = vm::selectMap,
                                    onLaunch = vm::quickPlay,
                                    onBack = vm::navigateBack
                                )
                                AppScreen.CHARACTERS_SHOP -> CharactersAndShopScreen(
                                    profile = profile,
                                    unlockedIds = unlockedIds,
                                    onSelectOrBuy = vm::selectOrBuyCharacter,
                                    onSelectEmote = vm::selectEmote,
                                    onBack = vm::navigateBack
                                )
                                AppScreen.MATCHMAKING -> MatchmakingScreen(
                                    lobbyState = lobbyState,
                                    mode = selectedMode,
                                    map = selectedMap,
                                    friends = friends,
                                    onJoinCode = { code -> vm.startMatchmaking(code) },
                                    onInviteFriend = vm::inviteFriendToLobby,
                                    onReconnect = vm::simulateReconnect,
                                    onStartMatch = { vm.startMatchRound(1) },
                                    onBack = vm::navigateBack
                                )
                                AppScreen.GAMEPLAY -> GameplayScreen(
                                    engine = vm.raceEngine,
                                    hud = raceHud,
                                    graphicsQuality = graphicsQuality,
                                    onHudTick = vm::onHudSnapshotTick,
                                    onEmoteClick = vm::triggerSelectedEmote,
                                    isMuted = profile.masterMuted,
                                    onToggleMute = vm::toggleMute,
                                    onExitRace = vm::navigateBack
                                )
                                AppScreen.RESULTS -> ResultsScreen(
                                    result = matchResult,
                                    onNextRound = vm::advanceToNextRound,
                                    onPlayAgain = vm::quickPlay,
                                    onMainMenu = vm::navigateBack
                                )
                                AppScreen.PROFILE_MISSIONS -> ProfileMissionsScreen(
                                    profile = profile,
                                    missions = missions,
                                    achievements = achievements,
                                    onUpdateUsername = vm::updateUsername,
                                    onClaimMission = vm::claimMission,
                                    onBack = vm::navigateBack
                                )
                                AppScreen.FRIENDS -> FriendsScreen(
                                    friends = friends,
                                    onAddFriend = vm::addFriend,
                                    onInviteFriend = { f ->
                                        vm.selectMode(GameMode.CUSTOM_ROOM)
                                        vm.startMatchmaking()
                                        vm.inviteFriendToLobby(f)
                                    },
                                    onToggleBlock = vm::toggleBlockFriend,
                                    onReportFriend = vm::reportFriend,
                                    onBack = vm::navigateBack
                                )
                                AppScreen.LEADERBOARD -> LeaderboardScreen(
                                    entries = leaderboard,
                                    onBack = vm::navigateBack
                                )
                                AppScreen.SETTINGS -> SettingsScreen(
                                    profile = profile,
                                    onUpdateSettings = vm::updateSettings,
                                    onPreviewTrack = vm::previewTrack,
                                    onBack = vm::navigateBack
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
