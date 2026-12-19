package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.db.GameProgressEntity
import com.example.data.model.UniverseCatalog
import com.example.ui.components.ClayCard
import com.example.ui.components.PastelSkyBackground
import com.example.ui.creatures.CreatureAvatar
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.StarGold

@Composable
fun GamesCatalogScreen(
    gameProgress: List<GameProgressEntity>,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onOpenGame: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val filters = listOf("All 25", "Favorites", "Original 15", "New 10", "Comfort", "Music", "Craft", "Design", "Puzzle", "Wonder")
    var selectedFilter by remember { mutableStateOf("All 25") }
    val progressMap = remember(gameProgress) { gameProgress.associateBy { it.gameId } }

    val filteredGames = remember(selectedFilter, progressMap) {
        when (selectedFilter) {
            "All 25" -> UniverseCatalog.miniGames
            "Favorites" -> UniverseCatalog.miniGames.filter { progressMap[it.id]?.isFavorite == true }
            "Original 15" -> UniverseCatalog.miniGames.filter { !it.isOriginalBonus }
            "New 10" -> UniverseCatalog.miniGames.filter { it.isOriginalBonus }
            else -> UniverseCatalog.miniGames.filter { it.category == selectedFilter }
        }
    }

    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text("25 Mini-Games", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "15 signature adventures + 10 brand-new original worlds.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { f ->
                    FilterChip(
                        selected = selectedFilter == f,
                        onClick = { selectedFilter = f },
                        label = { Text(f, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("filter_chip_${f.lowercase().replace(" ", "_")}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredGames.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Tap the heart on any mini-game to keep it cozy here.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredGames, key = { it.id }) { game ->
                        val gp = progressMap[game.id]
                        val mascot = UniverseCatalog.creatureById(game.mascotCreatureId) ?: UniverseCatalog.creatures.first()

                        ClayCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("catalog_game_${game.id}"),
                            onClick = { onOpenGame(game.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = game.softColor,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        CreatureAvatar(creature = mascot, size = 50.dp, animate = false)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${game.number.toString().padStart(2, '0')} • ${game.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1
                                        )
                                        if (game.isOriginalBonus) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFFFEBA1)
                                            ) {
                                                Text(
                                                    "NEW",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CocoaInk,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = game.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${game.world.title} • ${game.category}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = game.accentColor
                                        )
                                        if ((gp?.starsEarned ?: 0) > 0) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(12.dp))
                                                Text("${gp?.starsEarned}", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                                IconButton(onClick = { onToggleFavorite(game.id) }) {
                                    Icon(
                                        imageVector = if (gp?.isFavorite == true) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorite game",
                                        tint = if (gp?.isFavorite == true) Color(0xFFE582AC) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.onPrimaryContainer)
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
