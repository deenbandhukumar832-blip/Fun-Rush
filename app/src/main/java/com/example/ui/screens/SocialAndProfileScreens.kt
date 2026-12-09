package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.audio.MusicCatalog
import com.example.audio.MusicTrackDefinition
import com.example.data.AchievementEntity
import com.example.data.FriendEntity
import com.example.data.LeaderboardEntity
import com.example.data.MissionEntity
import com.example.data.PlayerProfileEntity
import com.example.model.GameCatalog
import com.example.model.GraphicsQuality
import com.example.ui.theme.RushCrimson
import com.example.ui.theme.RushCyan
import com.example.ui.theme.RushEmerald
import com.example.ui.theme.RushGold
import com.example.ui.theme.RushIndigoCard
import com.example.ui.theme.RushIndigoDark
import com.example.ui.theme.RushIndigoElevated
import com.example.ui.theme.RushIndigoSurface
import com.example.ui.theme.RushPink
import com.example.ui.theme.RushTextSecondary

@Composable
fun ProfileMissionsScreen(
    profile: PlayerProfileEntity,
    missions: List<MissionEntity>,
    achievements: List<AchievementEntity>,
    onUpdateUsername: (String) -> Unit,
    onClaimMission: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var nameInput by remember(profile.username) { mutableStateOf(profile.username) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RushIndigoDark, RushIndigoSurface)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        ScreenTopBar(title = "PROFILE, MISSIONS & SEASON REWARDS", onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Left: Profile & Username Moderation + Season Tier
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(color = RushIndigoCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Player Profile (Level ${profile.level})", style = MaterialTheme.typography.titleLarge, color = RushGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it.take(16) },
                                label = { Text("Username (Moderated)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("username_input")
                            )
                            Button(
                                onClick = { onUpdateUsername(nameInput) },
                                modifier = Modifier.height(48.dp).testTag("save_username_button")
                            ) { Text("SAVE") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Wins: ${profile.wins}", style = MaterialTheme.typography.titleMedium, color = RushEmerald)
                            Text("Crowns: ${profile.crowns}", style = MaterialTheme.typography.titleMedium, color = RushGold)
                            Text("Races: ${profile.racesPlayed}", style = MaterialTheme.typography.titleMedium, color = RushCyan)
                        }
                    }
                }

                val tier = 1 + profile.seasonXp / 200
                val tierProg = (profile.seasonXp % 200) / 200f
                Surface(color = RushIndigoCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Season Pass • Tier $tier", style = MaterialTheme.typography.titleMedium, color = RushPink)
                        LinearProgressIndicator(
                            progress = { tierProg },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = RushPink,
                            trackColor = RushIndigoDark
                        )
                        Text("${profile.seasonXp % 200} / 200 Season XP to next reward tier", style = MaterialTheme.typography.bodyMedium, color = RushTextSecondary)
                    }
                }

                // Achievements
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(achievements, key = { it.id }) { ach ->
                        Surface(color = RushIndigoCard, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ach.title, style = MaterialTheme.typography.titleMedium, color = if (ach.unlocked) RushGold else Color.White)
                                    Text(ach.description, style = MaterialTheme.typography.bodyMedium, color = RushTextSecondary)
                                }
                                Text(
                                    text = if (ach.unlocked) "UNLOCKED" else "${ach.currentCount}/${ach.targetCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ach.unlocked) RushEmerald else RushCyan
                                )
                            }
                        }
                    }
                }
            }

            // Right: Daily & Weekly Missions
            LazyColumn(
                modifier = Modifier.weight(1.25f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(missions, key = { it.id }) { m ->
                    val complete = m.currentCount >= m.targetCount
                    Surface(color = RushIndigoCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${if (m.isWeekly) "[WEEKLY]" else "[DAILY]"} ${m.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (m.isWeekly) RushPink else RushCyan
                                )
                                Text(m.description, style = MaterialTheme.typography.bodyMedium, color = RushTextSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (m.currentCount.toFloat() / m.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = RushGold,
                                    trackColor = RushIndigoDark
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = { onClaimMission(m.id) },
                                enabled = complete && !m.claimed,
                                colors = ButtonDefaults.buttonColors(containerColor = RushGold, contentColor = RushIndigoDark),
                                modifier = Modifier.height(48.dp).testTag("claim_mission_${m.id}")
                            ) {
                                Text(
                                    when {
                                        m.claimed -> "CLAIMED"
                                        complete -> "CLAIM ${m.rewardCoins}c"
                                        else -> "${m.currentCount}/${m.targetCount}"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FriendsScreen(
    friends: List<FriendEntity>,
    onAddFriend: (String) -> Unit,
    onInviteFriend: (FriendEntity) -> Unit,
    onToggleBlock: (FriendEntity) -> Unit,
    onReportFriend: (FriendEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var friendInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RushIndigoDark, RushIndigoSurface)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        ScreenTopBar(title = "FRIENDS & FAIR PLAY SAFETY", onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = friendInput,
                onValueChange = { friendInput = it.take(16) },
                placeholder = { Text("Enter friend username...") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("add_friend_input")
            )
            Button(
                onClick = {
                    if (friendInput.isNotBlank()) {
                        onAddFriend(friendInput)
                        friendInput = ""
                    }
                },
                modifier = Modifier.height(48.dp).testTag("add_friend_button")
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("ADD FRIEND")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(friends, key = { it.id }) { friend ->
                val ch = GameCatalog.allCharacters.firstOrNull { it.id == friend.characterId } ?: GameCatalog.allCharacters.first()
                Surface(color = RushIndigoCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(ch.primaryColor))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(friend.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(
                                    text = if (friend.isBlocked) "Blocked" else "Lv.${friend.level} • ${friend.crowns} Crowns • ${if (friend.isOnline) "Online" else "Offline"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (friend.isBlocked) RushCrimson else if (friend.isOnline) RushEmerald else RushTextSecondary
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (!friend.isBlocked) {
                                Button(
                                    onClick = { onInviteFriend(friend) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RushCyan, contentColor = RushIndigoDark),
                                    modifier = Modifier.height(48.dp).testTag("friend_invite_${friend.id}")
                                ) {
                                    Text("INVITE")
                                }
                            }
                            IconButton(
                                onClick = { onToggleBlock(friend) },
                                modifier = Modifier.size(48.dp).testTag("block_friend_${friend.id}")
                            ) {
                                Icon(Icons.Default.Block, contentDescription = "Block Player", tint = if (friend.isBlocked) RushCrimson else RushTextSecondary)
                            }
                            IconButton(
                                onClick = { onReportFriend(friend) },
                                modifier = Modifier.size(48.dp).testTag("report_friend_${friend.id}")
                            ) {
                                Icon(Icons.Default.Flag, contentDescription = "Report Player", tint = RushPink)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntity>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RushIndigoDark, RushIndigoSurface)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        ScreenTopBar(title = "CHAMPIONS LEADERBOARD", onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(entries, key = { _, item -> item.id }) { index, item ->
                val ch = GameCatalog.allCharacters.firstOrNull { it.id == item.characterId } ?: GameCatalog.allCharacters.first()
                Surface(
                    color = if (item.isSelf) RushIndigoElevated else RushIndigoCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(if (item.isSelf) 2.dp else 0.dp, if (item.isSelf) RushGold else Color.Transparent, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("#${index + 1}", style = MaterialTheme.typography.headlineMedium, color = if (index < 3) RushGold else RushTextSecondary, modifier = Modifier.width(44.dp))
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(ch.primaryColor))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(if (item.isSelf) "${item.playerName} (You)" else item.playerName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text("Level ${item.level} • ${item.wins} Wins", style = MaterialTheme.typography.bodyMedium, color = RushTextSecondary)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = "Crowns", tint = RushGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${item.crowns}", style = MaterialTheme.typography.titleLarge, color = RushGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    profile: PlayerProfileEntity,
    onUpdateSettings: (GraphicsQuality, Boolean, Boolean, Boolean, Float, Float, Boolean) -> Unit,
    onPreviewTrack: (MusicTrackDefinition) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val currentQuality = GraphicsQuality.entries.firstOrNull { it.name == profile.graphicsQuality } ?: GraphicsQuality.MEDIUM
    val allTracks = remember { listOf(MusicCatalog.lobbyTrack) + MusicCatalog.mapTracks }

    fun pushUpdate(
        q: GraphicsQuality = currentQuality,
        lobby: Boolean = profile.lobbyMusicEnabled,
        gameplay: Boolean = profile.gameplayMusicEnabled,
        sfx: Boolean = profile.sfxEnabled,
        mVol: Float = profile.musicVolume,
        sVol: Float = profile.sfxVolume,
        muted: Boolean = profile.masterMuted
    ) {
        onUpdateSettings(q, lobby, gameplay, sfx, mVol, sVol, muted)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RushIndigoDark, RushIndigoSurface)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        ScreenTopBar(title = "AUDIO STUDIO, GRAPHICS & SOUNDTRACK", onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Left: Audio Controls + Graphics Quality
            LazyColumn(
                modifier = Modifier.weight(1.05f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Surface(color = RushIndigoCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Music & Sound Controls", style = MaterialTheme.typography.titleLarge, color = RushGold)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Master Mute", style = MaterialTheme.typography.titleMedium, color = if (profile.masterMuted) RushPink else Color.White)
                                Switch(
                                    checked = profile.masterMuted,
                                    onCheckedChange = { pushUpdate(muted = it) },
                                    modifier = Modifier.testTag("master_mute_switch")
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Lobby Music", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                Switch(
                                    checked = profile.lobbyMusicEnabled,
                                    onCheckedChange = { pushUpdate(lobby = it) },
                                    modifier = Modifier.testTag("lobby_music_switch")
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Gameplay Music (15 Maps)", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                Switch(
                                    checked = profile.gameplayMusicEnabled,
                                    onCheckedChange = { pushUpdate(gameplay = it) },
                                    modifier = Modifier.testTag("gameplay_music_switch")
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Sound Effects (Jump/Dive/Win)", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                Switch(
                                    checked = profile.sfxEnabled,
                                    onCheckedChange = { pushUpdate(sfx = it) },
                                    modifier = Modifier.testTag("sfx_switch")
                                )
                            }

                            Text("Music Volume (${(profile.musicVolume * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = RushCyan)
                            Slider(
                                value = profile.musicVolume,
                                onValueChange = { pushUpdate(mVol = it) },
                                modifier = Modifier.testTag("music_volume_slider")
                            )

                            Text("SFX Volume (${(profile.sfxVolume * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = RushCyan)
                            Slider(
                                value = profile.sfxVolume,
                                onValueChange = { pushUpdate(sVol = it) },
                                modifier = Modifier.testTag("sfx_volume_slider")
                            )
                        }
                    }
                }

                item {
                    Surface(color = RushIndigoCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("3D Graphics Quality", style = MaterialTheme.typography.titleMedium, color = RushGold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GraphicsQuality.entries.forEach { q ->
                                    val selected = q == currentQuality
                                    Button(
                                        onClick = { pushUpdate(q = q) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selected) RushCyan else RushIndigoDark,
                                            contentColor = if (selected) RushIndigoDark else Color.White
                                        ),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("quality_${q.name}")
                                    ) {
                                        Text(q.label)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Right: FUN RUSH 16-Track Original Soundtrack Jukebox + Fair Play Info
            Column(
                modifier = Modifier.weight(1.25f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(color = RushIndigoCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = RushPink)
                            Spacer(Modifier.width(6.dp))
                            Text("FUN RUSH Soundtrack Jukebox (16 Original Tracks)", style = MaterialTheme.typography.titleMedium, color = RushGold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allTracks, key = { it.id }) { track ->
                                Surface(color = RushIndigoDark.copy(alpha = 0.7f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(track.trackTitle, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                            Text("${track.styleLabel} • ${track.bpm.toInt()} BPM", style = MaterialTheme.typography.bodyMedium, color = RushTextSecondary)
                                        }
                                        Button(
                                            onClick = { onPreviewTrack(track) },
                                            colors = ButtonDefaults.buttonColors(containerColor = RushCyan, contentColor = RushIndigoDark),
                                            modifier = Modifier.height(40.dp).testTag("preview_track_${track.id}")
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "Preview ${track.trackTitle}", modifier = Modifier.size(16.dp))
                                            Text("PLAY", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenTopBar(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
    }
}
