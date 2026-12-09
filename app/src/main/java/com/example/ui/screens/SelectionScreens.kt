package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProfileEntity
import com.example.game3d.CharacterPreviewView
import com.example.model.CharacterDefinition
import com.example.model.EmoteType
import com.example.model.GameCatalog
import com.example.model.GameMode
import com.example.model.MapDefinition
import com.example.ui.theme.RushCyan
import com.example.ui.theme.RushEmerald
import com.example.ui.theme.RushGold
import com.example.ui.theme.RushIndigoCard
import com.example.ui.theme.RushIndigoDark
import com.example.ui.theme.RushIndigoElevated
import com.example.ui.theme.RushIndigoSurface
import com.example.ui.theme.RushPink
import com.example.ui.theme.RushTextMuted
import com.example.ui.theme.RushTextSecondary

@Composable
fun ModeAndMapSelectScreen(
    selectedMode: GameMode,
    selectedMap: MapDefinition,
    onSelectMode: (GameMode) -> Unit,
    onSelectMap: (MapDefinition) -> Unit,
    onLaunch: () -> Unit,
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("MODES & 15 OBSTACLE MAPS", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
            Button(
                onClick = onLaunch,
                colors = ButtonDefaults.buttonColors(containerColor = RushGold, contentColor = RushIndigoDark),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp).testTag("launch_selected_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("PLAY ${selectedMap.name.uppercase()}", style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: 7 Game Modes list
            LazyColumn(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GameMode.entries) { mode ->
                    val isSelected = mode == selectedMode
                    Surface(
                        color = if (isSelected) RushIndigoElevated else RushIndigoCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) mode.badgeColor else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectMode(mode) }
                            .testTag("mode_item_${mode.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(mode.title, style = MaterialTheme.typography.titleMedium, color = mode.badgeColor)
                            Text(mode.subtitle, style = MaterialTheme.typography.bodyMedium, color = RushTextSecondary)
                        }
                    }
                }
            }

            // Right: 15 Unique Obstacle Maps grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1.9f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(GameCatalog.allMaps, key = { it.id }) { map ->
                    val isSelected = map.id == selectedMap.id
                    Surface(
                        color = if (isSelected) RushIndigoElevated else RushIndigoCard,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) RushGold else map.cardColor.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectMap(map) }
                            .testTag("map_card_${map.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.horizontalGradient(listOf(map.cardColor, map.accentColor)))
                            ) {
                                Text(
                                    text = "#${map.index + 1} • ${map.difficulty.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RushIndigoDark,
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(horizontal = 8.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = map.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = map.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RushTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CharactersAndShopScreen(
    profile: PlayerProfileEntity,
    unlockedIds: Set<String>,
    onSelectOrBuy: (CharacterDefinition) -> Unit,
    onSelectEmote: (EmoteType) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var inspectedChar by remember(profile.selectedCharacterId) {
        mutableStateOf(
            GameCatalog.allCharacters.firstOrNull { it.id == profile.selectedCharacterId }
                ?: GameCatalog.allCharacters.first()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RushIndigoDark, RushIndigoSurface)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column {
                    Text("30 RACERS & COSMETIC SHOP", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("All skins are 100% cosmetic • Fair play guaranteed", style = MaterialTheme.typography.labelSmall, color = RushEmerald)
                }
            }
            CurrencyBadge(icon = Icons.Default.Star, value = "${profile.coins}", tint = RushGold, label = "Coins")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: 3D Preview + Action + Emotes
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(RushIndigoCard)
                        .border(1.5.dp, inspectedChar.primaryColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                ) {
                    CharacterPreviewView(character = inspectedChar, modifier = Modifier.fillMaxSize())
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(inspectedChar.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("${inspectedChar.title} • ${inspectedChar.rarity}", style = MaterialTheme.typography.labelSmall, color = RushCyan)
                    }
                }

                val isUnlocked = unlockedIds.contains(inspectedChar.id) || inspectedChar.unlockCost == 0
                val isEquipped = profile.selectedCharacterId == inspectedChar.id
                Button(
                    onClick = { onSelectOrBuy(inspectedChar) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            isEquipped -> RushEmerald
                            isUnlocked -> RushCyan
                            else -> RushGold
                        },
                        contentColor = RushIndigoDark
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("equip_buy_character_button")
                ) {
                    Text(
                        text = when {
                            isEquipped -> "EQUIPPED"
                            isUnlocked -> "EQUIP RACER"
                            else -> "UNLOCK FOR ${inspectedChar.unlockCost} COINS"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                // Emote bar
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(EmoteType.entries) { emote ->
                        val active = profile.selectedEmoteId == emote.id
                        Surface(
                            color = if (active) RushPink else RushIndigoCard,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .clickable { onSelectEmote(emote) }
                                .padding(0.dp)
                                .testTag("emote_chip_${emote.id}")
                        ) {
                            Text(
                                text = "${emote.symbol} ${emote.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Right: 30 Cartoon Characters Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .weight(1.9f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GameCatalog.allCharacters, key = { it.id }) { ch ->
                    val unlocked = unlockedIds.contains(ch.id) || ch.unlockCost == 0
                    val equipped = profile.selectedCharacterId == ch.id
                    val selected = inspectedChar.id == ch.id
                    Surface(
                        color = if (selected) RushIndigoElevated else RushIndigoCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = when {
                                    equipped -> RushEmerald
                                    selected -> RushGold
                                    else -> Color.Transparent
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { inspectedChar = ch }
                            .testTag("character_tile_${ch.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(ch.primaryColor, ch.accentColor))),
                                contentAlignment = Alignment.Center
                            ) {
                                if (equipped) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Equipped", tint = Color.White, modifier = Modifier.size(18.dp))
                                } else if (!unlocked) {
                                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(ch.name, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = if (unlocked) ch.rarity else "${ch.unlockCost}c",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) RushCyan else RushGold
                            )
                        }
                    }
                }
            }
        }
    }
}
