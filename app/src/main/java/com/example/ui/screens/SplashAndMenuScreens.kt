package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PlayerProfileEntity
import com.example.game3d.CharacterPreviewView
import com.example.model.CharacterDefinition
import com.example.model.GameMode
import com.example.model.MapDefinition
import com.example.ui.AppScreen
import com.example.ui.theme.RushCyan
import com.example.ui.theme.RushEmerald
import com.example.ui.theme.RushGold
import com.example.ui.theme.RushIndigoCard
import com.example.ui.theme.RushIndigoDark
import com.example.ui.theme.RushIndigoElevated
import com.example.ui.theme.RushIndigoSurface
import com.example.ui.theme.RushPink
import com.example.ui.theme.RushPurple
import com.example.ui.theme.RushTextSecondary

@Composable
fun SplashScreen() {
    var targetProgress by remember { mutableFloatStateOf(0.1f) }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1500),
        label = "splash_progress"
    )
    LaunchedEffect(Unit) {
        targetProgress = 1f
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_splash_hero_1796822789779),
            contentDescription = "Fun Rush obstacle course artwork",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            RushIndigoDark.copy(alpha = 0.45f),
                            RushIndigoDark.copy(alpha = 0.88f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "FUN RUSH",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp),
                color = RushGold
            )
            Text(
                text = "ULTIMATE OBSTACLE RACE",
                style = MaterialTheme.typography.headlineMedium,
                color = RushCyan
            )
            Spacer(modifier = Modifier.height(24.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .width(280.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = RushGold,
                trackColor = RushIndigoCard
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Loading 15 Courses & 30 Racers...",
                style = MaterialTheme.typography.bodyMedium,
                color = RushTextSecondary
            )
        }
    }
}

@Composable
fun MainMenuScreen(
    profile: PlayerProfileEntity,
    selectedCharacter: CharacterDefinition,
    selectedMode: GameMode,
    selectedMap: MapDefinition,
    onNavigate: (AppScreen) -> Unit,
    onQuickPlay: () -> Unit,
    onCreateCustomRoom: () -> Unit,
    onToggleMute: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(RushIndigoDark, RushIndigoSurface, Color(0xFF281D59))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: Profile badge, currencies, and quick icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(RushIndigoCard)
                        .border(1.5.dp, RushGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clickable { onNavigate(AppScreen.PROFILE_MISSIONS) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("profile_header_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(selectedCharacter.primaryColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "L${profile.level}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RushIndigoDark
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = profile.username,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Season Tier ${1 + profile.seasonXp / 200}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RushCyan
                        )
                    }
                }

                // Currency + Top Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CurrencyBadge(icon = Icons.Default.Star, value = "${profile.coins}", tint = RushGold, label = "Coins")
                    CurrencyBadge(icon = Icons.Default.EmojiEvents, value = "${profile.crowns}", tint = RushPink, label = "Crowns")

                    MenuIconButton(
                        icon = Icons.Default.Leaderboard,
                        description = "Leaderboard",
                        tag = "leaderboard_button",
                        onClick = { onNavigate(AppScreen.LEADERBOARD) }
                    )
                    MenuIconButton(
                        icon = Icons.Default.Group,
                        description = "Friends",
                        tag = "friends_button",
                        onClick = { onNavigate(AppScreen.FRIENDS) }
                    )
                    MenuIconButton(
                        icon = if (profile.masterMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        description = if (profile.masterMuted) "Unmute Audio" else "Mute Audio",
                        tag = "menu_mute_button",
                        onClick = onToggleMute
                    )
                    MenuIconButton(
                        icon = Icons.Default.Settings,
                        description = "Settings",
                        tag = "settings_button",
                        onClick = { onNavigate(AppScreen.SETTINGS) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main 3-column Landscape Arena
            Row(
                modifier = Modifier
                    .fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Navigation Rail Cards
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MenuTileButton(
                        title = "Characters & Shop",
                        subtitle = "30 Racers • Emotes",
                        icon = Icons.Default.Face,
                        accent = RushPink,
                        tag = "characters_shop_button",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.CHARACTERS_SHOP) }
                    )
                    MenuTileButton(
                        title = "Modes & 15 Maps",
                        subtitle = selectedMap.name,
                        icon = Icons.Default.Map,
                        accent = RushCyan,
                        tag = "modes_maps_button",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.MODE_MAP_SELECT) }
                    )
                    MenuTileButton(
                        title = "Missions & Rewards",
                        subtitle = "Daily • Weekly • Season",
                        icon = Icons.Default.Person,
                        accent = RushEmerald,
                        tag = "missions_button",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.PROFILE_MISSIONS) }
                    )
                }

                // Center Interactive 3D Character Pedestal
                Box(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(RushIndigoElevated, RushIndigoDark.copy(alpha = 0.85f))
                            )
                        )
                        .border(1.5.dp, RushCyan.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                ) {
                    CharacterPreviewView(
                        character = selectedCharacter,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = selectedCharacter.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "${selectedCharacter.rarity} • Drag to Rotate 3D",
                            style = MaterialTheme.typography.labelSmall,
                            color = RushTextSecondary
                        )
                    }
                }

                // Right Launch & Mode Box
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = RushIndigoCard,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .border(1.5.dp, selectedMode.badgeColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .clickable { onNavigate(AppScreen.MODE_MAP_SELECT) }
                            .testTag("mode_summary_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedMode.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = selectedMode.badgeColor
                                )
                                Text(
                                    text = "CHANGE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RushGold
                                )
                            }
                            Text(
                                text = selectedMode.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RushTextSecondary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(RushIndigoDark.copy(alpha = 0.6f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(selectedMap.cardColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${selectedMap.name} (${selectedMap.difficulty.label})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onCreateCustomRoom,
                        colors = ButtonDefaults.buttonColors(containerColor = RushPurple, contentColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("custom_room_button")
                    ) {
                        Text("CUSTOM ROOM / CODE", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = onQuickPlay,
                        colors = ButtonDefaults.buttonColors(containerColor = RushGold, contentColor = RushIndigoDark),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .testTag("play_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(30.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedMode == GameMode.OFFLINE_PRACTICE) "PRACTICE NOW" else "PLAY RACE!",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CurrencyBadge(icon: ImageVector, value: String, tint: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(RushIndigoCard)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

@Composable
fun MenuIconButton(icon: ImageVector, description: String, tag: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(RushIndigoCard)
            .testTag(tag)
    ) {
        Icon(icon, contentDescription = description, tint = Color.White)
    }
}

@Composable
fun MenuTileButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(RushIndigoCard)
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = accent)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = RushTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
