package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.SoundCue
import com.example.audio.UniverseAudioEngine
import com.example.data.model.MiniGameDefinition
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.StarGold

/**
 * Shared cozy frame for all 25 mini-games: safe insets, gentle top bar,
 * audio mute, favorite heart, pause menu, and star saving feedback.
 */
@Composable
fun MiniGameShell(
    game: MiniGameDefinition,
    sessionPoints: Int,
    hint: String,
    isFavorite: Boolean,
    isMuted: Boolean,
    quietMode: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleMute: () -> Unit,
    onSaveStars: (score: Int, stars: Int) -> Unit,
    content: @Composable () -> Unit
) {
    var paused by remember { mutableStateOf(false) }

    val bgTop = if (quietMode) MaterialTheme.colorScheme.background else game.world.skyTop
    val bgBot = if (quietMode) MaterialTheme.colorScheme.surface else game.world.skyBottom

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                ) {
                    IconButton(
                        onClick = {
                            if (sessionPoints > 0) onSaveStars(sessionPoints, (sessionPoints / 4).coerceIn(1, 3))
                            onBack()
                        },
                        modifier = Modifier.testTag("game_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to universe")
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color(0xFFE582AC) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleMute) {
                    Icon(
                        if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        contentDescription = "Toggle audio"
                    )
                }
                IconButton(onClick = { paused = true }) {
                    Icon(Icons.Rounded.Pause, contentDescription = "Pause")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Gentle score pill + manual collect star button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                        Text("Joy: $sessionPoints", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = game.softColor.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = game.world.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = CocoaInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main interactive game playfield
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                content()
            }
        }
    }

    if (paused) {
        AlertDialog(
            onDismissRequest = { paused = false },
            title = { Text("Take a soft breath") },
            text = { Text("${game.title} will wait right here. Your progress saves automatically whenever you step out.") },
            confirmButton = {
                Button(onClick = { paused = false }) { Text("Keep Playing") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        paused = false
                        onSaveStars(sessionPoints, if (sessionPoints > 0) (sessionPoints / 4).coerceIn(1, 3) else 1)
                        onBack()
                    }
                ) { Text("Save & Exit") }
            }
        )
    }
}

data class GameCallbacks(
    val audio: UniverseAudioEngine,
    val onSaveStars: (score: Int, stars: Int) -> Unit,
    val onBack: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onToggleMute: () -> Unit,
    val isFavorite: Boolean,
    val isMuted: Boolean,
    val quietMode: Boolean,
    val reducedMotion: Boolean
)

fun UniverseAudioEngine.playCue(cue: SoundCue) = this.play(cue)
