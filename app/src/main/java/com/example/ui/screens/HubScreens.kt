package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.CreatureEntity
import com.example.data.db.DecorationEntity
import com.example.data.db.GameProgressEntity
import com.example.data.db.ProfileEntity
import com.example.data.model.CreatureMood
import com.example.data.model.MiniGameDefinition
import com.example.data.model.UniverseCatalog
import com.example.data.model.WorldId
import com.example.ui.components.ClayCard
import com.example.ui.components.PastelSkyBackground
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StarPill
import com.example.ui.creatures.CreatureAvatar
import com.example.ui.creatures.accessoryFromId
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.StarGold
import kotlin.math.roundToInt

@Composable
fun UniverseHubScreen(
    profile: ProfileEntity?,
    gameProgress: List<GameProgressEntity>,
    creatures: List<CreatureEntity>,
    decorations: List<DecorationEntity>,
    surpriseGreeting: String,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onOpenGame: (String) -> Unit,
    onOpenWorldMap: () -> Unit,
    onOpenGamesCatalog: () -> Unit,
    onOpenProfileSwitch: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDecorations: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenBackups: () -> Unit,
    onPetMascot: () -> Unit
) {
    val mascotId = profile?.mascotId ?: "c_mochi_cloud"
    val mascotDef = UniverseCatalog.creatureById(mascotId) ?: UniverseCatalog.creatures.first()
    val mascotState = creatures.firstOrNull { it.creatureId == mascotDef.id }
    val progressMap = remember(gameProgress) { gameProgress.associateBy { it.gameId } }
    val favoriteGames = remember(gameProgress) {
        UniverseCatalog.miniGames.filter { progressMap[it.id]?.isFavorite == true }
    }
    val featuredGames = remember(favoriteGames) {
        if (favoriteGames.isNotEmpty()) favoriteGames.take(6)
        else listOf("cloud_cuddler", "jellyfish_lullaby", "mooncake_bakery", "teacup_bonsai", "firefly_jar", "dewdrop_harp")
            .mapNotNull { UniverseCatalog.gameById(it) }
    }
    val placedDecos = remember(decorations) {
        decorations.filter { it.placedInHub }.mapNotNull { d ->
            UniverseCatalog.decorations.firstOrNull { it.id == d.decorationId }
        }
    }

    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: "The Little Universe",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${creatures.count { it.unlocked }}/${UniverseCatalog.creatures.size} friends • ${gameProgress.count { it.timesPlayed > 0 }}/25 explored",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StarPill(stars = profile?.totalStars ?: 0, onClick = onOpenAchievements)
                        IconButton(onClick = onOpenProfileSwitch, modifier = Modifier.testTag("hub_switch_profile")) {
                            Icon(Icons.Rounded.SwitchAccount, contentDescription = "Switch profile")
                        }
                        IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("hub_settings")) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                        }
                    }
                }
            }

            // Living Miniature Diorama Hero Banner + Interactive Mascot
            item {
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = "Floating miniature universe island",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(195.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(195.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xFF332642).copy(alpha = 0.62f))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.9f),
                                border = BorderStroke(2.dp, Color.White),
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CreatureAvatar(
                                        creature = mascotDef,
                                        size = 62.dp,
                                        mood = CreatureMood.HAPPY,
                                        accessory = accessoryFromId(mascotState?.accessoryId ?: "none"),
                                        animate = !reducedMotion,
                                        onTap = onPetMascot
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = surpriseGreeting,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap ${mascotDef.name} for a cozy chime",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.86f)
                                )
                            }
                        }
                    }
                }
            }

            // Quick shortcut chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HubQuickChip("Profile", Icons.Rounded.Person, Modifier.weight(1f), "hub_profile", onOpenProfile)
                    HubQuickChip("Decor", Icons.Rounded.Spa, Modifier.weight(1f), "hub_decor", onOpenDecorations)
                    HubQuickChip("Badges", Icons.Rounded.EmojiEvents, Modifier.weight(1f), "hub_badges", onOpenAchievements)
                    HubQuickChip("Backup", Icons.Rounded.Save, Modifier.weight(1f), "hub_backup", onOpenBackups)
                }
            }

            // Floating Worlds Strip
            item {
                SectionHeaderRow(
                    title = "Floating Islands",
                    subtitle = "10 miniature worlds gently drifting in your sky",
                    actionLabel = "World Map",
                    onAction = onOpenWorldMap
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(WorldId.entries) { world ->
                        FloatingWorldCard(
                            world = world,
                            gameCount = UniverseCatalog.gamesForWorld(world).size,
                            quietMode = quietMode,
                            reducedMotion = reducedMotion,
                            onClick = {
                                val firstGame = UniverseCatalog.gamesForWorld(world).firstOrNull()
                                if (firstGame != null) onOpenGame(firstGame.id)
                            }
                        )
                    }
                }
            }

            // Cozy Mini-Games Row
            item {
                SectionHeaderRow(
                    title = if (favoriteGames.isNotEmpty()) "Your Cozy Favorites" else "Gentle Picks for Today",
                    subtitle = "No timers, no game overs — just smile & play",
                    actionLabel = "All 25",
                    onAction = onOpenGamesCatalog
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    featuredGames.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { game ->
                                CompactGameCard(
                                    game = game,
                                    progress = progressMap[game.id],
                                    modifier = Modifier.weight(1f),
                                    onClick = { onOpenGame(game.id) }
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Placed Hub Decorations Shelf
            if (placedDecos.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        title = "Your Hub Keepsakes",
                        subtitle = "Treasures currently decorating your sky",
                        actionLabel = "Arrange",
                        onAction = onOpenDecorations
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(placedDecos) { deco ->
                            ClayCard(
                                containerColor = if (quietMode) MaterialTheme.colorScheme.surfaceVariant else deco.accentColor.copy(alpha = 0.45f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                                    Text(deco.title, style = MaterialTheme.typography.labelLarge)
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
private fun HubQuickChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    ClayCard(
        modifier = modifier.testTag(testTag),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
private fun FloatingWorldCard(
    world: WorldId,
    gameCount: Int,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val floatY = if (!reducedMotion) {
        val t = rememberInfiniteTransition(label = "island_${world.id}")
        val v by t.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(tween(2200 + (world.ordinal * 180), easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "island_y"
        )
        v
    } else 0f

    val mascot = UniverseCatalog.gamesForWorld(world).firstOrNull()?.mascotCreatureId
        ?.let { UniverseCatalog.creatureById(it) } ?: UniverseCatalog.creatures.first()

    ClayCard(
        modifier = Modifier
            .width(156.dp)
            .offset { IntOffset(0, floatY.roundToInt()) }
            .testTag("world_card_${world.id}"),
        containerColor = if (quietMode) MaterialTheme.colorScheme.surfaceVariant else world.softColor.copy(alpha = 0.85f),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = if (quietMode) 0.14f else 0.78f),
                modifier = Modifier.size(66.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CreatureAvatar(creature = mascot, size = 54.dp, animate = !reducedMotion)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = world.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "$gameCount mini-games",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CompactGameCard(
    game: MiniGameDefinition,
    progress: GameProgressEntity?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val mascot = UniverseCatalog.creatureById(game.mascotCreatureId) ?: UniverseCatalog.creatures.first()
    ClayCard(
        modifier = modifier.testTag("game_card_${game.id}"),
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = game.softColor,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CreatureAvatar(creature = mascot, size = 40.dp, animate = false)
                    }
                }
                if (progress?.isFavorite == true) {
                    Icon(Icons.Rounded.Favorite, contentDescription = "Favorite", tint = Color(0xFFE582AC), modifier = Modifier.size(18.dp))
                } else if ((progress?.starsEarned ?: 0) > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                        Text("${progress?.starsEarned}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = game.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InteractiveWorldMapScreen(
    gameProgress: List<GameProgressEntity>,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onOpenGame: (String) -> Unit
) {
    var selectedWorld by remember { mutableStateOf<WorldId?>(null) }
    val progressMap = remember(gameProgress) { gameProgress.associateBy { it.gameId } }

    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("Interactive World Map", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Tap any floating island to visit its mini-games.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 96.dp)
            ) {
                val mapW = maxWidth
                val mapH = maxHeight

                // Connecting dotted sky trail
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path()
                    WorldId.entries.forEachIndexed { idx, w ->
                        val px = w.mapX * size.width
                        val py = w.mapY * size.height
                        if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(
                        path = path,
                        color = if (quietMode) Color.White.copy(alpha = 0.25f) else Color(0xFFB5A2D6).copy(alpha = 0.55f),
                        style = Stroke(
                            width = 5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 14f), 0f)
                        )
                    )
                }

                // 10 Floating islands
                WorldId.entries.forEach { world ->
                    val gamesInWorld = UniverseCatalog.gamesForWorld(world)
                    val mascot = gamesInWorld.firstOrNull()?.mascotCreatureId
                        ?.let { UniverseCatalog.creatureById(it) } ?: UniverseCatalog.creatures.first()
                    val nodeSize = 72.dp
                    val xOffset = (mapW * world.mapX) - (nodeSize / 2)
                    val yOffset = (mapH * world.mapY) - (nodeSize / 2)

                    Column(
                        modifier = Modifier
                            .offset(x = xOffset, y = yOffset)
                            .width(106.dp)
                            .clickable { selectedWorld = world }
                            .testTag("map_island_${world.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (quietMode) world.accentColor.copy(alpha = 0.35f) else world.softColor,
                            border = BorderStroke(2.dp, Color.White),
                            modifier = Modifier.size(nodeSize)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CreatureAvatar(creature = mascot, size = 54.dp, animate = !reducedMotion)
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = world.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    selectedWorld?.let { world ->
        val games = UniverseCatalog.gamesForWorld(world)
        ModalBottomSheet(onDismissRequest = { selectedWorld = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(world.title, style = MaterialTheme.typography.headlineMedium)
                Text(world.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                games.forEach { game ->
                    val mascot = UniverseCatalog.creatureById(game.mascotCreatureId) ?: UniverseCatalog.creatures.first()
                    val gp = progressMap[game.id]
                    ClayCard(
                        containerColor = game.softColor.copy(alpha = 0.65f),
                        onClick = {
                            selectedWorld = null
                            onOpenGame(game.id)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CreatureAvatar(creature = mascot, size = 48.dp, animate = false)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(game.title, style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                                Text(game.tagline, style = MaterialTheme.typography.bodySmall, color = CocoaInk.copy(alpha = 0.72f))
                                if ((gp?.timesPlayed ?: 0) > 0) {
                                    Text("Played ${gp?.timesPlayed}× • ${gp?.starsEarned} stars", style = MaterialTheme.typography.labelSmall, color = CocoaInk.copy(alpha = 0.75f))
                                }
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = CocoaInk)
                        }
                    }
                }
            }
        }
    }
}
