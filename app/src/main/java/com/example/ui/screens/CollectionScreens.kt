package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.AchievementEntity
import com.example.data.db.CreatureEntity
import com.example.data.db.DecorationEntity
import com.example.data.model.CreatureAccessory
import com.example.data.model.CreatureDefinition
import com.example.data.model.CreatureMood
import com.example.data.model.UniverseCatalog
import com.example.ui.components.ClayCard
import com.example.ui.components.PastelSkyBackground
import com.example.ui.creatures.CreatureAvatar
import com.example.ui.creatures.accessoryFromId
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatureAlbumScreen(
    creatures: List<CreatureEntity>,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onCustomizeCreature: (creatureId: String, accessoryId: String, nickname: String, affectionDelta: Int) -> Unit,
    onOpenGame: (String) -> Unit
) {
    val stateMap = remember(creatures) { creatures.associateBy { it.creatureId } }
    var selectedCreature by remember { mutableStateOf<CreatureDefinition?>(null) }

    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("Creature Album", style = MaterialTheme.typography.headlineLarge)
            Text(
                "${creatures.count { it.unlocked }} of ${UniverseCatalog.creatures.size} adorable friends befriended",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 108.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(UniverseCatalog.creatures, key = { it.id }) { def ->
                    val state = stateMap[def.id]
                    val unlocked = state?.unlocked == true
                    val acc = accessoryFromId(state?.accessoryId ?: "none")

                    ClayCard(
                        containerColor = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        onClick = { selectedCreature = def }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when (def.rarity) {
                                        "Secret" -> Color(0xFFE7D6FF)
                                        "Rare" -> Color(0xFFFFEBA1)
                                        else -> Color(0xFFD9F3E6)
                                    }
                                ) {
                                    Text(
                                        def.rarity,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CocoaInk,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "Locked", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            CreatureAvatar(
                                creature = def,
                                size = 78.dp,
                                mood = if (unlocked) CreatureMood.HAPPY else CreatureMood.SLEEPY,
                                accessory = acc,
                                animate = unlocked && !reducedMotion,
                                modifier = Modifier.alpha(if (unlocked) 1f else 0.42f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state?.nickname?.takeIf { it.isNotBlank() } ?: def.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (unlocked) def.title else def.unlockHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    selectedCreature?.let { def ->
        val state = stateMap[def.id]
        val unlocked = state?.unlocked == true
        var mood by remember(def.id) { mutableStateOf(CreatureMood.HAPPY) }
        var accessory by remember(def.id) { mutableStateOf(accessoryFromId(state?.accessoryId ?: "none")) }
        var nickname by remember(def.id) { mutableStateOf(state?.nickname ?: "") }

        ModalBottomSheet(onDismissRequest = { selectedCreature = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = def.world.softColor,
                    border = BorderStroke(2.dp, Color.White),
                    modifier = Modifier.size(136.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CreatureAvatar(
                            creature = def,
                            size = 112.dp,
                            mood = mood,
                            accessory = accessory,
                            onTap = {
                                if (unlocked) {
                                    mood = CreatureMood.EXCITED
                                    onCustomizeCreature(def.id, accessory.id, nickname, 1)
                                }
                            }
                        )
                    }
                }
                Text(def.name, style = MaterialTheme.typography.headlineMedium)
                Text(
                    if (unlocked) def.personality else "Discover by: ${def.unlockHint}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (unlocked) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFE582AC), modifier = Modifier.size(18.dp))
                        Text("Affection: ${state?.affection ?: 1} (tap friend to cuddle!)", style = MaterialTheme.typography.labelMedium)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CreatureMood.entries) { m ->
                            FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text(m.label) })
                        }
                    }
                    Text("Dress Up Accessory", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CreatureAccessory.entries) { a ->
                            FilterChip(selected = accessory == a, onClick = { accessory = a }, label = { Text(a.label) })
                        }
                    }
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { nickname = it.take(20) },
                        label = { Text("Optional sweet nickname") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onCustomizeCreature(def.id, accessory.id, nickname, 0)
                            selectedCreature = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Style")
                    }
                } else {
                    def.unlockGameId?.let { gid ->
                        Button(
                            onClick = {
                                selectedCreature = null
                                onOpenGame(gid)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Play to Meet ${def.name}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DecorationCollectionScreen(
    decorations: List<DecorationEntity>,
    totalStars: Int,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onTogglePlaced: (String) -> Unit
) {
    val stateMap = remember(decorations) { decorations.associateBy { it.decorationId } }
    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Decorations", style = MaterialTheme.typography.headlineMedium)
                    Text("Place unlocked treasures on your universe hub ($totalStars stars)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items(UniverseCatalog.decorations, key = { it.id }) { def ->
                    val st = stateMap[def.id]
                    val unlocked = st?.unlocked == true
                    ClayCard(
                        containerColor = if (unlocked) def.accentColor.copy(alpha = if (quietMode) 0.25f else 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(48.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (unlocked) StarGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(def.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (unlocked) def.description else "Unlocks softly at ${def.unlockStars} stars",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (unlocked) {
                                Switch(
                                    checked = st?.placedInHub == true,
                                    onCheckedChange = { onTogglePlaced(def.id) }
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
fun AchievementsScreen(
    achievements: List<AchievementEntity>,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit
) {
    val stateMap = remember(achievements) { achievements.associateBy { it.achievementId } }
    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Keepsakes & Badges", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "${achievements.count { it.unlocked }} / ${UniverseCatalog.achievements.size} collected",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items(UniverseCatalog.achievements, key = { it.id }) { def ->
                    val st = stateMap[def.id]
                    val unlocked = st?.unlocked == true
                    val prog = (st?.progress ?: 0).coerceAtMost(def.targetCount)
                    val fraction = if (def.targetCount > 0) prog.toFloat() / def.targetCount else 0f

                    ClayCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (unlocked) Color(0xFFFFEBA1) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = if (unlocked) StarGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(def.title, style = MaterialTheme.typography.titleMedium)
                                Text(def.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("$prog/${def.targetCount}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
