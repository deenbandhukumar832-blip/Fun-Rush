package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FriendEntity
import com.example.game3d.GameSurfaceView
import com.example.game3d.MatchPhase
import com.example.game3d.RaceEngine
import com.example.game3d.RaceHudSnapshot
import com.example.game3d.TeamSide
import com.example.model.GameMode
import com.example.model.GraphicsQuality
import com.example.model.MapDefinition
import com.example.ui.LobbyUiState
import com.example.ui.MatchResultUiState
import com.example.ui.theme.RushCyan
import com.example.ui.theme.RushEmerald
import com.example.ui.theme.RushGold
import com.example.ui.theme.RushIndigoCard
import com.example.ui.theme.RushIndigoDark
import com.example.ui.theme.RushIndigoSurface
import com.example.ui.theme.RushPink
import com.example.ui.theme.RushPurple
import com.example.ui.theme.RushTextSecondary
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun MatchmakingScreen(
    lobbyState: LobbyUiState,
    mode: GameMode,
    map: MapDefinition,
    friends: List<FriendEntity>,
    onJoinCode: (String) -> Unit,
    onInviteFriend: (FriendEntity) -> Unit,
    onReconnect: () -> Unit,
    onStartMatch: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var codeInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RushIndigoDark, RushIndigoSurface)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column {
                    Text("${mode.title.uppercase()} • ${map.name}", style = MaterialTheme.typography.headlineMedium, color = RushGold)
                    Text(lobbyState.statusText, style = MaterialTheme.typography.bodyMedium, color = RushCyan)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = RushIndigoCard, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = "ROOM CODE: ${lobbyState.roomCode}",
                        style = MaterialTheme.typography.titleMedium,
                        color = RushGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                IconButton(
                    onClick = onReconnect,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(RushIndigoCard).testTag("reconnect_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reconnect", tint = RushCyan)
                }
                Button(
                    onClick = onStartMatch,
                    colors = ButtonDefaults.buttonColors(containerColor = RushEmerald, contentColor = RushIndigoDark),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp).testTag("start_match_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Text("START RACE (${lobbyState.joinedPlayers.size}/${lobbyState.targetPlayers})", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (lobbyState.networkNotice.isNotBlank()) {
            Text(lobbyState.networkNotice, style = MaterialTheme.typography.labelSmall, color = RushEmerald, modifier = Modifier.padding(start = 48.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Room Code Join + Invite Friends
            Column(
                modifier = Modifier.weight(0.95f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(color = RushIndigoCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Join Room Code", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it.uppercase().take(6) },
                                placeholder = { Text("FR1234") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("room_code_input")
                            )
                            Button(
                                onClick = { if (codeInput.isNotBlank()) onJoinCode(codeInput) },
                                modifier = Modifier.height(48.dp).testTag("join_room_code_button")
                            ) {
                                Text("JOIN")
                            }
                        }
                    }
                }

                Surface(color = RushIndigoCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Invite Friends", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(friends.filter { !it.isBlocked }, key = { it.id }) { f ->
                                Surface(
                                    color = RushIndigoDark.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.clickable { onInviteFriend(f) }.testTag("invite_friend_${f.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = "Invite", tint = RushCyan, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(f.name, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Right: 32-Player Lobby Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1.8f).fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(lobbyState.joinedPlayers) { slot ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (slot.isPlayer) RushGold.copy(alpha = 0.25f) else RushIndigoCard)
                            .border(
                                width = 1.dp,
                                color = if (slot.isPlayer) RushGold else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(slot.character.primaryColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = slot.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (slot.isPlayer) RushGold else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameplayScreen(
    engine: RaceEngine,
    hud: RaceHudSnapshot,
    graphicsQuality: GraphicsQuality,
    onHudTick: (RaceHudSnapshot) -> Unit,
    onEmoteClick: () -> Unit,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onExitRace: () -> Unit
) {
    BackHandler(onBack = onExitRace)

    Box(modifier = Modifier.fillMaxSize()) {
        // Real-Time 3D OpenGL ES Viewport
        GameSurfaceView(
            engine = engine,
            graphicsQuality = graphicsQuality,
            onHudTick = onHudTick,
            modifier = Modifier.fillMaxSize()
        )

        // Camera swipe control zone across upper viewport
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(engine) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        engine.cameraYaw = (engine.cameraYaw - dragAmount.x * 0.006f)
                        engine.cameraPitch = (engine.cameraPitch + dragAmount.y * 0.004f).coerceIn(0.18f, 0.85f)
                    }
                }
        )

        // Top HUD Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = RushIndigoDark.copy(alpha = 0.78f), shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = if (hud.isSurvival) {
                            "ALIVE ${hud.aliveCount}/${hud.totalPlayers} • ${hud.survivalRemainingSec.toInt()}s"
                        } else {
                            "QUALIFIED ${hud.qualifiedCount}/${hud.qualifyQuota}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = RushGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Surface(color = RushIndigoDark.copy(alpha = 0.78f), shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = "ROUND ${hud.roundNumber}/${hud.totalRounds} • #${hud.playerRank}",
                        style = MaterialTheme.typography.titleMedium,
                        color = RushCyan,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                if (hud.playerTeam != TeamSide.NONE) {
                    Surface(color = RushIndigoDark.copy(alpha = 0.78f), shape = RoundedCornerShape(12.dp)) {
                        Text(
                            text = "BLUE ${hud.blueScore} - ${hud.pinkScore} PINK",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Course Progress + Exit
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    LinearProgressIndicator(
                        progress = { hud.progressFraction },
                        modifier = Modifier
                            .width(140.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = RushEmerald,
                        trackColor = RushIndigoDark.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "${(hud.progressFraction * 100).toInt()}% • ${"%.1f".format(hud.elapsedSec)}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(RushIndigoDark.copy(alpha = 0.78f))
                        .testTag("hud_mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isMuted) "Unmute Audio" else "Mute Audio",
                        tint = if (isMuted) RushPink else RushGold
                    )
                }
                IconButton(
                    onClick = onExitRace,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(RushIndigoDark.copy(alpha = 0.78f))
                        .testTag("exit_race_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Leave Race", tint = Color.White)
                }
            }
        }

        // Center Countdown / Event Banner
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 66.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (hud.phase == MatchPhase.COUNTDOWN) {
                Text(
                    text = if (hud.countdownValue > 0) "${hud.countdownValue}" else "GO!",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp),
                    color = RushGold
                )
            }
            if (hud.bannerText.isNotBlank()) {
                Surface(color = RushIndigoDark.copy(alpha = 0.85f), shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = hud.bannerText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (hud.playerEliminated) RushPink else RushEmerald,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }
            if (hud.activeEmoteText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(color = RushPurple.copy(alpha = 0.9f), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = hud.activeEmoteText,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Bottom Touch Controls: Left Virtual Joystick + Right Jump / Dive / Emote
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            VirtualJoystick(
                onMove = { jx, jy ->
                    engine.joyX = jx
                    engine.joyY = jy
                },
                modifier = Modifier.testTag("virtual_joystick")
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                ActionCircleButton(
                    label = "EMOTE",
                    color = RushPurple,
                    sizeDp = 56,
                    tag = "emote_button",
                    onClick = onEmoteClick
                )
                ActionCircleButton(
                    label = "DIVE",
                    color = RushCyan,
                    sizeDp = 72,
                    tag = "dive_button",
                    onClick = { engine.requestDive() }
                )
                ActionCircleButton(
                    label = "JUMP",
                    color = RushGold,
                    sizeDp = 86,
                    tag = "jump_button",
                    onClick = { engine.requestJump() }
                )
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    val maxRadiusPx = 95f

    Box(
        modifier = modifier
            .size(132.dp)
            .clip(CircleShape)
            .background(RushIndigoDark.copy(alpha = 0.45f))
            .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobX = 0f
                        knobY = 0f
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobX = 0f
                        knobY = 0f
                        onMove(0f, 0f)
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val nx = knobX + dragAmount.x
                    val ny = knobY + dragAmount.y
                    val dist = hypot(nx, ny)
                    if (dist > maxRadiusPx) {
                        knobX = (nx / dist) * maxRadiusPx
                        knobY = (ny / dist) * maxRadiusPx
                    } else {
                        knobX = nx
                        knobY = ny
                    }
                    onMove((knobX / maxRadiusPx).coerceIn(-1f, 1f), (knobY / maxRadiusPx).coerceIn(-1f, 1f))
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobX.roundToInt(), knobY.roundToInt()) }
                .size(54.dp)
                .clip(CircleShape)
                .background(RushGold.copy(alpha = 0.9f))
                .border(2.dp, Color.White, CircleShape)
        )
    }
}

@Composable
private fun ActionCircleButton(
    label: String,
    color: Color,
    sizeDp: Int,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.9f))
            .border(2.5.dp, Color.White, CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        if (label == "EMOTE") {
            Icon(Icons.Default.EmojiEmotions, contentDescription = "Emote", tint = Color.White)
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = RushIndigoDark
            )
        }
    }
}

@Composable
fun ResultsScreen(
    result: MatchResultUiState,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit
) {
    BackHandler(onBack = onMainMenu)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(RushIndigoSurface, RushIndigoDark)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = RushIndigoCard,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .width(560.dp)
                .border(2.dp, if (result.qualified) RushGold else RushPink, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = "Result Trophy",
                    tint = if (result.qualified) RushGold else RushPink,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = when {
                        result.wonMatch -> "CHAMPION! CROWN EARNED!"
                        result.qualified -> "ROUND ${result.roundNumber} QUALIFIED!"
                        else -> "ELIMINATED IN ROUND ${result.roundNumber}"
                    },
                    style = MaterialTheme.typography.displayMedium,
                    color = if (result.qualified) RushGold else RushPink
                )
                Text(
                    text = "${result.modeTitle} • ${result.mapName} • Rank #${result.rank}",
                    style = MaterialTheme.typography.titleMedium,
                    color = RushTextSecondary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    CurrencyBadge(icon = Icons.Default.Star, value = "+${result.coinsEarned} Coins", tint = RushGold, label = "Earned Coins")
                    Surface(color = RushIndigoDark, shape = RoundedCornerShape(14.dp)) {
                        Text(
                            text = "+${result.xpEarned} XP",
                            style = MaterialTheme.typography.titleMedium,
                            color = RushCyan,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onMainMenu,
                        colors = ButtonDefaults.buttonColors(containerColor = RushIndigoDark, contentColor = Color.White),
                        modifier = Modifier.height(50.dp).testTag("results_menu_button")
                    ) {
                        Text("MAIN MENU")
                    }
                    if (result.canAdvanceRound) {
                        Button(
                            onClick = onNextRound,
                            colors = ButtonDefaults.buttonColors(containerColor = RushEmerald, contentColor = RushIndigoDark),
                            modifier = Modifier.height(50.dp).testTag("next_round_button")
                        ) {
                            Text("NEXT ROUND (${result.roundNumber + 1}/${result.totalRounds})")
                        }
                    } else {
                        Button(
                            onClick = onPlayAgain,
                            colors = ButtonDefaults.buttonColors(containerColor = RushGold, contentColor = RushIndigoDark),
                            modifier = Modifier.height(50.dp).testTag("play_again_button")
                        ) {
                            Text("PLAY AGAIN")
                        }
                    }
                }
            }
        }
    }
}
