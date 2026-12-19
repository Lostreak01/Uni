package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.audio.SoundCue
import com.example.data.model.CreatureMood
import com.example.data.model.MiniGameDefinition
import com.example.data.model.UniverseCatalog
import com.example.ui.components.ClayCard
import com.example.ui.creatures.CreatureAvatar
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

// 21 — PEBBLE BALANCE (Original Bonus #6)
@Composable
fun PebbleBalanceGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val pebbleCols = listOf(Color(0xFFD8D0E6), Color(0xFFC4DFD2), Color(0xFFFFDEC8), Color(0xFFD1E5F5), Color(0xFFFFD8E8))
    val stack = remember { mutableStateListOf(Pair(0f, 118f)) }
    var nextOffset by remember { mutableFloatStateOf(0f) }
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Stack tranquil river pebbles in quiet balance",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFEDF7F3)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                nextOffset = ((pos.x - size.width / 2f) / 140f).coerceIn(-0.45f, 0.45f)
                                val w = (112f - stack.size * 10f).coerceAtLeast(48f)
                                stack.add(nextOffset to w)
                                joy += 2
                                cb.audio.play(SoundCue.CHIME)
                            }
                        }
                ) {
                    val cx = size.width / 2f
                    val baseY = size.height * 0.84f
                    drawOval(Color(0xFFC4DFD2).copy(alpha = 0.6f), Offset(cx - 180f, baseY - 20f), Size(360f, 60f))
                    stack.forEachIndexed { idx, (off, w) ->
                        val py = baseY - idx * 44f
                        val px = cx + off * 46f
                        drawOval(pebbleCols[idx % pebbleCols.size], Offset(px - w, py - 24f), Size(w * 2f, 48f))
                        drawOval(Color.White.copy(alpha = 0.4f), Offset(px - w * 0.55f, py - 14f), Size(w * 0.6f, 12f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    val w = (112f - stack.size * 10f).coerceAtLeast(48f)
                    stack.add((Random.nextFloat() * 0.2f - 0.1f) to w)
                    joy += 2
                    cb.audio.play(SoundCue.CHIME)
                }, modifier = Modifier.weight(1f)) { Text("Place Pebble") }
                Button(onClick = {
                    stack.clear()
                    stack.add(0f to 118f)
                    cb.audio.play(SoundCue.WATER)
                }, modifier = Modifier.weight(1f)) { Text("Reset Cairn") }
            }
        }
    }
}

// 22 — WINDCHIME TERRACE (Original Bonus #7)
@Composable
fun WindchimeTerraceGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val freqs = listOf(523.25, 587.33, 659.25, 783.99, 880.00, 1046.50)
    val cols = listOf(Color(0xFFBFE3FF), Color(0xFFD8C7FF), Color(0xFFFFC8DD), Color(0xFFBDEED6), Color(0xFFFFEBA1), Color(0xFFFFD6BA))
    val sway = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f) }
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Swipe a breeze across the chimes to hear crystal chords",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFEDF6FF)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                val idx = ((change.position.x / size.width) * freqs.size).toInt().coerceIn(0, freqs.lastIndex)
                                if (abs(sway[idx]) < 12f) {
                                    sway[idx] = 24f * (if (Random.nextBoolean()) 1f else -1f)
                                    joy += 1
                                    cb.audio.playNote(freqs[idx], 560)
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                val idx = ((pos.x / size.width) * freqs.size).toInt().coerceIn(0, freqs.lastIndex)
                                sway[idx] = 26f
                                joy += 1
                                cb.audio.playNote(freqs[idx], 620)
                            }
                        }
                ) {
                    val barY = size.height * 0.16f
                    drawRoundRect(Color(0xFFC5A888), Offset(40f, barY), Size(size.width - 80f, 20f), CornerRadius(10f, 10f))
                    freqs.indices.forEach { i ->
                        val x = ((i + 1f) / (freqs.size + 1f)) * size.width
                        val len = 140f + (freqs.size - i) * 42f
                        val s = sway[i]
                        drawLine(Color(0xFF9E8CA8), Offset(x, barY + 20f), Offset(x + s * 0.3f, barY + 60f), strokeWidth = 4f)
                        drawRoundRect(cols[i], Offset(x - 16f + s * 0.5f, barY + 60f), Size(32f, len), CornerRadius(14f, 14f))
                        if (abs(s) > 0.2f) sway[i] = s * 0.88f
                    }
                }
            }
            Button(
                onClick = {
                    joy += 2
                    freqs.forEachIndexed { i, f ->
                        sway[i] = 22f
                        cb.audio.playNote(f, 520)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Send Gentle Breeze ♪") }
        }
    }
}

// 23 — MOSS TERRARIUM (Original Bonus #8)
@Composable
fun MossTerrariumGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val layers = listOf("Pebbles" to Color(0xFFD8D0E6), "Moss" to Color(0xFF9AD4AD), "Ferns" to Color(0xFF69B58C), "Dew Beads" to Color(0xFFBFE3FF))
    val items = remember { mutableStateListOf<Pair<Offset, Color>>() }
    var activeLayer by remember { mutableIntStateOf(2) }
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Tap inside the glass globe to layer cozy moss & ferns",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFECFBF2)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(activeLayer) {
                            detectTapGestures { pos ->
                                items.add(Offset(pos.x / size.width, pos.y / size.height) to layers[activeLayer].second)
                                joy += 1
                                cb.audio.play(SoundCue.FLUFF)
                            }
                        }
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = minOf(cx, cy) * 0.78f
                    drawCircle(Color.White.copy(alpha = 0.7f), r, Offset(cx, cy))
                    drawArc(Color(0xFFC5B49A), 18f, 144f, true, Offset(cx - r, cy - r), Size(r * 2f, r * 2f))
                    drawArc(Color(0xFF9AD4AD), 14f, 152f, false, Offset(cx - r * 0.96f, cy - r * 0.5f), Size(r * 1.92f, r * 1.2f), style = Stroke(24f, cap = StrokeCap.Round))
                    items.forEach { (norm, col) ->
                        drawCircle(col, 24f, Offset(norm.x * size.width, norm.y * size.height))
                    }
                    drawCircle(Color.White.copy(alpha = 0.9f), r, Offset(cx, cy), style = Stroke(10f))
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(layers.indices.toList()) { i ->
                    FilterChip(selected = activeLayer == i, onClick = { activeLayer = i; cb.audio.play(SoundCue.TAP) }, label = { Text(layers[i].first) })
                }
            }
            Button(onClick = { items.clear(); cb.audio.play(SoundCue.WATER) }, modifier = Modifier.fillMaxWidth()) { Text("Refresh Terrarium") }
        }
    }
}

// 24 — PILLOW FORT ARCHITECT (Original Bonus #9)
@Composable
fun PillowFortGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val pillowCols = listOf(Color(0xFFFFC8DD), Color(0xFFD8C7FF), Color(0xFFBFE3FF), Color(0xFFFFEBA1))
    var lightsOn by remember { mutableStateOf(true) }
    var cushionCount by remember { mutableIntStateOf(3) }
    var colorIdx by remember { mutableIntStateOf(0) }
    var joy by remember { mutableIntStateOf(0) }
    val bear = UniverseCatalog.creatureById("c_dozy_bear") ?: UniverseCatalog.creatures.first()

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Stack cozy cushions & drape fairy lights for movie night",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            ClayCard(
                modifier = Modifier.fillMaxWidth().weight(1f),
                containerColor = if (lightsOn) Color(0xFF3E3158) else Color(0xFF211A33)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Canopy sheet
                        val roof = Path().apply {
                            moveTo(size.width * 0.08f, size.height * 0.65f)
                            lineTo(size.width * 0.5f, size.height * 0.14f)
                            lineTo(size.width * 0.92f, size.height * 0.65f)
                            close()
                        }
                        drawPath(roof, pillowCols[colorIdx].copy(alpha = 0.65f))
                        if (lightsOn) {
                            for (i in 0..8) {
                                val lx = size.width * (0.14f + i * 0.09f)
                                val ly = size.height * (0.28f + sin(i * 0.8) .toFloat() * 0.04f)
                                drawCircle(Color(0xFFFFEBA1).copy(alpha = 0.35f), 22f, Offset(lx, ly))
                                drawCircle(Color(0xFFFFF6C9), 7f, Offset(lx, ly))
                            }
                        }
                        // Cushion stacks
                        repeat(cushionCount.coerceAtMost(6)) { i ->
                            val cx = size.width * (0.22f + (i % 4) * 0.18f)
                            val cy = size.height * (0.78f - (i / 4) * 0.1f)
                            drawRoundRect(pillowCols[(i + colorIdx) % pillowCols.size], Offset(cx - 52f, cy - 28f), Size(104f, 56f), CornerRadius(24f, 24f))
                        }
                    }
                    Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp)) {
                        CreatureAvatar(creature = bear, size = 96.dp, mood = if (lightsOn) CreatureMood.HAPPY else CreatureMood.SLEEPY)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { cushionCount = (cushionCount % 6) + 1; joy += 1; cb.audio.play(SoundCue.FLUFF) }, modifier = Modifier.weight(1f)) { Text("Add Pillow") }
                Button(onClick = { lightsOn = !lightsOn; joy += 1; cb.audio.play(SoundCue.SPARKLE) }, modifier = Modifier.weight(1f)) { Text(if (lightsOn) "Dim Lights" else "Fairy Lights") }
                Button(onClick = { colorIdx = (colorIdx + 1) % pillowCols.size; cb.audio.play(SoundCue.TAP) }, modifier = Modifier.weight(1f)) { Text("Blanket") }
            }
        }
    }
}

// 25 — DEWDROP HARP (Original Bonus #10)
@Composable
fun DewdropHarpGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val notes = listOf(392.00, 440.00, 523.25, 587.33, 659.25, 783.99, 880.00)
    val glow = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f, 0f) }
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Pluck shining morning dewdrops stretched across silk arcs",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFEBF9FF)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                val idx = ((change.position.x / size.width) * notes.size).toInt().coerceIn(0, notes.lastIndex)
                                if (glow[idx] < 0.35f) {
                                    glow[idx] = 1f
                                    joy += 1
                                    cb.audio.playNote(notes[idx], 640)
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                val idx = ((pos.x / size.width) * notes.size).toInt().coerceIn(0, notes.lastIndex)
                                glow[idx] = 1f
                                joy += 1
                                cb.audio.playNote(notes[idx], 700)
                            }
                        }
                ) {
                    drawRect(Brush.verticalGradient(listOf(Color(0xFFD6F4FF), Color(0xFFECFBF2))))
                    notes.indices.forEach { i ->
                        val x = ((i + 1f) / (notes.size + 1f)) * size.width
                        val g = glow[i]
                        val stringPath = Path().apply {
                            moveTo(x, size.height * 0.14f)
                            quadraticTo(x + g * 24f, size.height * 0.5f, x, size.height * 0.86f)
                        }
                        drawPath(stringPath, Color.White.copy(alpha = 0.85f), style = Stroke(if (g > 0.1f) 7f else 4f))
                        val dropY = size.height * (0.28f + (i % 3) * 0.18f)
                        drawCircle(Color(0xFF8ED6EE).copy(alpha = 0.35f + g * 0.45f), 26f + g * 20f, Offset(x, dropY))
                        drawCircle(Color.White.copy(alpha = 0.9f), 10f, Offset(x - 6f, dropY - 6f))
                        if (g > 0.01f) glow[i] = (g - 0.06f).coerceAtLeast(0f)
                    }
                }
            }
            Button(
                onClick = {
                    joy += 2
                    notes.forEachIndexed { i, f -> glow[i] = 1f; cb.audio.playNote(f, 580) }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Shimmer Arpeggio ♪") }
        }
    }
}
