package com.example.ui.games

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.audio.SoundCue
import com.example.data.model.CreatureAccessory
import com.example.data.model.CreatureMood
import com.example.data.model.MiniGameDefinition
import com.example.data.model.UniverseCatalog
import com.example.ui.components.ClayCard
import com.example.ui.creatures.CreatureAvatar
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

// 01 — CLOUD CUDDLER
@Composable
fun CloudCuddlerGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val cloudNames = listOf("Puffy", "Cotton", "Breeze", "Marshmallow")
    val cloudTraits = listOf("Loves gentle ear pats", "Hums sleepy tunes", "Floats extra high", "Blushes easily")
    val cloudColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFEDF5), Color(0xFFEDF6FF), Color(0xFFF3ECFF))
    val accessories = listOf(CreatureAccessory.NONE, CreatureAccessory.BOW, CreatureAccessory.HALO, CreatureAccessory.LEAF, CreatureAccessory.CROWN, CreatureAccessory.BERET)

    var activeIdx by remember { mutableIntStateOf(0) }
    var fluffLevel by remember { mutableIntStateOf(1) }
    var joy by remember { mutableIntStateOf(0) }
    var mood by remember { mutableStateOf(CreatureMood.IDLE) }
    val accPerCloud = remember { mutableStateListOf(CreatureAccessory.BOW, CreatureAccessory.NONE, CreatureAccessory.HALO, CreatureAccessory.LEAF) }
    val bunny = UniverseCatalog.creatureById("c_mochi_cloud") ?: UniverseCatalog.creatures.first()

    val fluffScale by animateFloatAsState(
        targetValue = 0.92f + fluffLevel * 0.08f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        label = "fluff_scale"
    )

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Pat, fluff & dress your little cloud family",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cloudNames.indices.toList()) { i ->
                    FilterChip(
                        selected = activeIdx == i,
                        onClick = {
                            activeIdx = i
                            mood = CreatureMood.HAPPY
                            cb.audio.play(SoundCue.FLUFF)
                        },
                        label = { Text(cloudNames[i]) }
                    )
                }
            }

            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp),
                containerColor = Color(0xFFDCEEFF).copy(alpha = 0.55f),
                onClick = {
                    joy += 1
                    mood = if (joy % 3 == 0) CreatureMood.EXCITED else CreatureMood.HAPPY
                    fluffLevel = ((fluffLevel) % 4) + 1
                    cb.audio.play(SoundCue.FLUFF)
                }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = minOf(size.width, size.height) * 0.24f * fluffScale
                        val tint = cloudColors[activeIdx]
                        drawCircle(tint.copy(alpha = 0.55f), r * 1.45f, Offset(cx, cy))
                        drawCircle(tint, r * 0.9f, Offset(cx - r * 0.85f, cy + r * 0.12f))
                        drawCircle(tint, r * 0.9f, Offset(cx + r * 0.85f, cy + r * 0.12f))
                        drawCircle(tint, r * 1.05f, Offset(cx, cy - r * 0.18f))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CreatureAvatar(
                            creature = bunny.copy(primaryColor = cloudColors[activeIdx]),
                            size = (128 * fluffScale).dp,
                            mood = mood,
                            accessory = accPerCloud[activeIdx],
                            onTap = {
                                joy += 2
                                mood = CreatureMood.EXCITED
                                cb.audio.play(SoundCue.POP)
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(cloudNames[activeIdx], style = MaterialTheme.typography.headlineMedium)
                        Text(cloudTraits[activeIdx], style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tiny Accessories", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(accessories) { acc ->
                        FilterChip(
                            selected = accPerCloud[activeIdx] == acc,
                            onClick = {
                                accPerCloud[activeIdx] = acc
                                joy += 1
                                mood = CreatureMood.HAPPY
                                cb.audio.play(SoundCue.SPARKLE)
                            },
                            label = { Text(acc.label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            fluffLevel = ((fluffLevel) % 4) + 1
                            joy += 1
                            mood = CreatureMood.EXCITED
                            cb.audio.play(SoundCue.FLUFF)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Fluff Cloud") }
                    Button(
                        onClick = {
                            mood = CreatureMood.SLEEPY
                            cb.audio.play(SoundCue.LULLABY)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Tuck Nap") }
                }
            }
        }
    }
}

// 02 — JELLYFISH LULLABY
@Composable
fun JellyfishLullabyGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val notes = listOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25, 587.33)
    val noteNames = listOf("C", "D", "E", "G", "A", "C'", "D'")
    val colors = listOf(
        Color(0xFFD8C7FF), Color(0xFFBFE3FF), Color(0xFFFFC8DD),
        Color(0xFFBDEED6), Color(0xFFFFEBA1), Color(0xFFFFD6BA), Color(0xFFD1D8FF)
    )
    val pulseRadii = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f, 0f) }
    var lastMelody by remember { mutableStateOf("Tap any jellyfish to begin a song") }
    var joy by remember { mutableIntStateOf(0) }
    var autoPlaying by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            for (i in pulseRadii.indices) {
                if (pulseRadii[i] > 0f) pulseRadii[i] = (pulseRadii[i] - 0.045f).coerceAtLeast(0f)
            }
            delay(32L)
        }
    }

    LaunchedEffect(autoPlaying) {
        val melody = listOf(0, 2, 3, 5, 4, 3, 2, 0)
        var step = 0
        while (autoPlaying) {
            val idx = melody[step % melody.size]
            pulseRadii[idx] = 1f
            cb.audio.playNote(notes[idx], 520)
            lastMelody = "Ocean Lullaby • ${noteNames[idx]}"
            step++
            delay(680L)
        }
    }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = lastMelody,
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                containerColor = Color(0xFF1F2A56).copy(alpha = 0.88f)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val w = size.width
                                val h = size.height
                                var hit = -1
                                for (i in notes.indices) {
                                    val jx = ((i + 1).toFloat() / (notes.size + 1)) * w
                                    val jy = (0.30f + (i % 3) * 0.21f) * h
                                    if (hypot(offset.x - jx, offset.y - jy) < 76f) {
                                        hit = i
                                        break
                                    }
                                }
                                if (hit >= 0) {
                                    pulseRadii[hit] = 1f
                                    joy += 1
                                    lastMelody = "Played note ${noteNames[hit]} ♪"
                                    cb.audio.playNote(notes[hit], 600)
                                }
                            }
                        }
                ) {
                    // Ambient water glow
                    drawRect(
                        Brush.verticalGradient(
                            listOf(Color(0xFF283A73), Color(0xFF1A2348))
                        )
                    )
                    // Jellyfish bells
                    for (i in notes.indices) {
                        val jx = ((i + 1).toFloat() / (notes.size + 1)) * size.width
                        val jy = (0.30f + (i % 3) * 0.21f) * size.height
                        val p = pulseRadii[i]
                        if (p > 0f) {
                            drawCircle(
                                color = colors[i].copy(alpha = p * 0.55f),
                                radius = 44f + (1f - p) * 110f,
                                center = Offset(jx, jy),
                                style = Stroke(5f)
                            )
                        }
                        // Tentacles
                        for (t in -1..1) {
                            val tx = jx + t * 14f
                            val path = Path().apply {
                                moveTo(tx, jy + 18f)
                                quadraticTo(tx + 8f, jy + 46f, tx - 6f, jy + 76f)
                            }
                            drawPath(path, colors[i].copy(alpha = 0.72f), style = Stroke(5f, cap = StrokeCap.Round))
                        }
                        drawArc(
                            color = colors[i].copy(alpha = 0.92f),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(jx - 38f, jy - 34f),
                            size = Size(76f, 70f)
                        )
                        drawCircle(Color.White.copy(alpha = 0.65f), 8f, Offset(jx - 14f, jy - 12f))
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { autoPlaying = !autoPlaying }, modifier = Modifier.weight(1f)) {
                    Text(if (autoPlaying) "Stop Lullaby" else "Play Auto Lullaby")
                }
                Button(
                    onClick = {
                        notes.indices.forEach { pulseRadii[it] = 1f }
                        joy += 2
                        cb.audio.play(SoundCue.DISCOVERY)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Glow All ♪") }
            }
        }
    }
}

// 06 — STAR SWEEPER
@Composable
fun StarSweeperGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val stars = remember {
        mutableStateListOf(
            Offset(0.22f, 0.22f), Offset(0.76f, 0.18f), Offset(0.45f, 0.34f),
            Offset(0.18f, 0.56f), Offset(0.80f, 0.52f), Offset(0.60f, 0.70f),
            Offset(0.32f, 0.74f)
        )
    }
    val gathered = remember { mutableStateListOf<Offset>() }
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Tap baby stars to guide them home",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                containerColor = Color(0xFF282046)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                val nx = pos.x / size.width
                                val ny = pos.y / size.height
                                val hitIdx = stars.indexOfFirst { hypot(it.x - nx, it.y - ny) < 0.12f }
                                if (hitIdx >= 0) {
                                    val st = stars.removeAt(hitIdx)
                                    gathered.add(st)
                                    joy += 2
                                    cb.audio.play(SoundCue.SPARKLE)
                                }
                            }
                        }
                ) {
                    // Constellation lines
                    for (i in 0 until gathered.size - 1) {
                        val a = Offset(gathered[i].x * size.width, gathered[i].y * size.height)
                        val b = Offset(gathered[i + 1].x * size.width, gathered[i + 1].y * size.height)
                        drawLine(Color(0xFFFFEBA1).copy(alpha = 0.65f), a, b, strokeWidth = 4f)
                    }
                    // Crescent moon nest
                    val mx = size.width * 0.5f
                    val my = size.height * 0.87f
                    drawCircle(Color(0xFFFFE8A6).copy(alpha = 0.3f), 58f, Offset(mx, my))
                    drawCircle(Color(0xFFFFE8A6), 34f, Offset(mx, my))
                    drawCircle(Color(0xFF282046), 28f, Offset(mx + 12f, my - 8f))

                    // Lost stars
                    stars.forEach { s ->
                        val p = Offset(s.x * size.width, s.y * size.height)
                        drawCircle(Color(0xFFFFEBA1).copy(alpha = 0.35f), 32f, p)
                        drawCircle(Color(0xFFFFF4C4), 16f, p)
                    }
                    // Home constellation stars
                    gathered.forEach { s ->
                        val p = Offset(s.x * size.width, s.y * size.height)
                        drawCircle(Color(0xFFFFC8DD).copy(alpha = 0.55f), 20f, p)
                        drawCircle(Color.White, 9f, p)
                    }
                }
            }
            Button(
                onClick = {
                    stars.clear()
                    gathered.clear()
                    repeat(7) {
                        stars.add(Offset(Random.nextFloat() * 0.72f + 0.14f, Random.nextFloat() * 0.58f + 0.12f))
                    }
                    cb.audio.play(SoundCue.CHIME)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (stars.isEmpty()) "New Constellation! ★" else "Scatter Fresh Stars")
            }
        }
    }
}

// 07 — FISHY DREAMS
@Composable
fun FishyDreamsGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val stones = remember { mutableStateListOf(Offset(0.28f, 0.78f), Offset(0.54f, 0.82f), Offset(0.75f, 0.76f)) }
    val ripples = remember { mutableStateListOf<Pair<Offset, Float>>() }
    var targetFish by remember { mutableStateOf(Offset(0.5f, 0.45f)) }
    var fishPos by remember { mutableStateOf(Offset(0.3f, 0.42f)) }
    var joy by remember { mutableIntStateOf(0) }
    var placingStones by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            fishPos = Offset(
                fishPos.x + (targetFish.x - fishPos.x) * 0.06f,
                fishPos.y + (targetFish.y - fishPos.y) * 0.06f
            )
            for (i in ripples.indices.reversed()) {
                val (o, p) = ripples[i]
                if (p >= 1f) ripples.removeAt(i) else ripples[i] = o to (p + 0.04f)
            }
            delay(32L)
        }
    }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = if (placingStones) "Tap to place glowing dream stones" else "Tap the water so fish follow your ripples",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(placingStones) {
                            detectTapGestures { pos ->
                                val norm = Offset(pos.x / size.width, pos.y / size.height)
                                if (placingStones) {
                                    stones.add(norm)
                                    joy += 1
                                    cb.audio.play(SoundCue.CHIME)
                                } else {
                                    targetFish = norm
                                    ripples.add(norm to 0f)
                                    joy += 1
                                    cb.audio.play(SoundCue.WATER)
                                }
                            }
                        }
                ) {
                    drawRect(Brush.verticalGradient(listOf(Color(0xFFC2EEFF), Color(0xFF8ECAE6))))
                    // Glowing stones
                    stones.forEachIndexed { idx, s ->
                        val p = Offset(s.x * size.width, s.y * size.height)
                        val c = if (idx % 2 == 0) Color(0xFFD8C7FF) else Color(0xFFFFD6BA)
                        drawOval(c.copy(alpha = 0.85f), Offset(p.x - 28f, p.y - 18f), Size(56f, 36f))
                        drawCircle(Color.White.copy(alpha = 0.5f), 8f, Offset(p.x - 8f, p.y - 6f))
                    }
                    // Ripples
                    ripples.forEach { (o, prog) ->
                        drawCircle(
                            Color.White.copy(alpha = (1f - prog) * 0.7f),
                            radius = 18f + prog * 120f,
                            center = Offset(o.x * size.width, o.y * size.height),
                            style = Stroke(4f)
                        )
                    }
                    // Dream fish trio
                    listOf(0f to 0f, -0.09f to 0.08f, 0.08f to 0.1f).forEachIndexed { i, (dx, dy) ->
                        val fx = (fishPos.x + dx) * size.width
                        val fy = (fishPos.y + dy) * size.height
                        val col = listOf(Color(0xFFFFC8DD), Color(0xFFFFEBA1), Color(0xFFD8C7FF))[i]
                        drawOval(col, Offset(fx - 26f, fy - 16f), Size(52f, 32f))
                        val tail = Path().apply {
                            moveTo(fx - 24f, fy)
                            lineTo(fx - 44f, fy - 16f)
                            lineTo(fx - 44f, fy + 16f)
                            close()
                        }
                        drawPath(tail, col.copy(alpha = 0.85f))
                        drawCircle(Color(0xFF423650), 3.5f, Offset(fx + 14f, fy - 3f))
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = !placingStones, onClick = { placingStones = false }, label = { Text("Ripple Play") }, modifier = Modifier.weight(1f))
                FilterChip(selected = placingStones, onClick = { placingStones = true }, label = { Text("Place Stones") }, modifier = Modifier.weight(1f))
                Button(onClick = { stones.clear(); cb.audio.play(SoundCue.WATER) }) { Text("Clear") }
            }
        }
    }
}

// 11 — BUBBLE PLANET
private data class BubblePal(val pos: Offset, val radius: Float, val color: Color, val mood: String)

@Composable
fun BubblePlanetGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val palette = listOf(Color(0xFFFFC8DD), Color(0xFFD8C7FF), Color(0xFFBFE3FF), Color(0xFFBDEED6), Color(0xFFFFEBA1))
    val moods = listOf("Giggles", "Sleepy", "Dreamy", "Bouncy", "Shy")
    var colorA by remember { mutableIntStateOf(0) }
    var colorB by remember { mutableIntStateOf(2) }
    val bubbles = remember { mutableStateListOf<BubblePal>() }
    var joy by remember { mutableIntStateOf(0) }

    fun mixedColor(): Color {
        val a = palette[colorA]
        val b = palette[colorB]
        return Color((a.red + b.red) / 2f, (a.green + b.green) / 2f, (a.blue + b.blue) / 2f, 0.82f)
    }

    LaunchedEffect(Unit) {
        while (true) {
            for (i in bubbles.indices.reversed()) {
                val b = bubbles[i]
                val ny = b.pos.y - 0.008f
                val nx = b.pos.x + sin((ny * 10f).toDouble()).toFloat() * 0.003f
                if (ny < 0.08f) bubbles.removeAt(i) else bubbles[i] = b.copy(pos = Offset(nx, ny))
            }
            delay(32L)
        }
    }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Mix two pastel drops & blow giggling bubbles",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(colorA, colorB) {
                            detectTapGestures { p ->
                                val norm = Offset(p.x / size.width, p.y / size.height)
                                val poppedIdx = bubbles.indexOfFirst {
                                    hypot((it.pos.x - norm.x) * size.width, (it.pos.y - norm.y) * size.height) < it.radius + 16f
                                }
                                if (poppedIdx >= 0) {
                                    bubbles.removeAt(poppedIdx)
                                    joy += 2
                                    cb.audio.play(SoundCue.POP)
                                } else {
                                    bubbles.add(BubblePal(norm, Random.nextFloat() * 26f + 34f, mixedColor(), moods.random()))
                                    joy += 1
                                    cb.audio.play(SoundCue.WATER)
                                }
                            }
                        }
                ) {
                    drawRect(Brush.verticalGradient(listOf(Color(0xFFEBF9FF), Color(0xFFF6EEFF))))
                    bubbles.forEach { b ->
                        val c = Offset(b.pos.x * size.width, b.pos.y * size.height)
                        drawCircle(b.color, b.radius, c)
                        drawCircle(Color.White.copy(alpha = 0.7f), b.radius * 0.24f, Offset(c.x - b.radius * 0.34f, c.y - b.radius * 0.34f))
                        drawCircle(Color(0xFF423650), 3.5f, Offset(c.x - b.radius * 0.25f, c.y))
                        drawCircle(Color(0xFF423650), 3.5f, Offset(c.x + b.radius * 0.25f, c.y))
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                palette.forEachIndexed { idx, col ->
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (colorA == idx) colorB = (idx + 1) % palette.size else {
                                    colorB = colorA
                                    colorA = idx
                                }
                                cb.audio.play(SoundCue.TAP)
                            },
                        shape = CircleShape,
                        color = col,
                        border = BorderStroke(if (idx == colorA || idx == colorB) 3.dp else 1.dp, if (idx == colorA || idx == colorB) MaterialTheme.colorScheme.primary else Color.White)
                    ) {}
                }
                Button(onClick = {
                    repeat(3) {
                        bubbles.add(BubblePal(Offset(Random.nextFloat() * 0.6f + 0.2f, 0.78f), Random.nextFloat() * 24f + 32f, mixedColor(), moods.random()))
                    }
                    joy += 2
                    cb.audio.play(SoundCue.POP)
                }) { Text("Blow!") }
            }
        }
    }
}
