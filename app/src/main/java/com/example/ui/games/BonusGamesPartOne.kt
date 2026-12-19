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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.model.MiniGameDefinition
import com.example.ui.components.ClayCard
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

// 16 — TEACUP BONSAI (Original Bonus #1)
@Composable
fun TeacupBonsaiGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val blossomCols = listOf(Color(0xFFFFC8DD), Color(0xFFBDEED6), Color(0xFFFFEBA1), Color(0xFFD8C7FF))
    var growth by remember { mutableIntStateOf(2) }
    var colorIdx by remember { mutableIntStateOf(0) }
    var teaSteam by remember { mutableIntStateOf(1) }
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Mist & nurture a tiny blooming bonsai in a teacup",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFECFBF2)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.68f
                    // Teacup
                    drawOval(Color(0xFFFFFBF4), Offset(cx - 110f, cy - 10f), Size(220f, 105f))
                    drawArc(Color(0xFFFFD8E8), 0f, 180f, true, Offset(cx - 110f, cy - 6f), Size(220f, 120f))
                    drawOval(Color(0xFF9CD4B5), Offset(cx - 95f, cy - 22f), Size(190f, 40f))
                    // Curved trunk
                    val trunk = Path().apply {
                        moveTo(cx, cy - 8f)
                        quadraticTo(cx - 32f, cy - 120f, cx + 18f, cy - 190f)
                    }
                    drawPath(trunk, Color(0xFF8B6A55), style = Stroke(24f, cap = StrokeCap.Round))
                    // Foliage puffs scaling with growth
                    val foliageCol = blossomCols[colorIdx]
                    val puffCount = growth.coerceIn(1, 7)
                    for (i in 0 until puffCount) {
                        val angle = i * (2.0 * PI / puffCount)
                        val px = cx + (cos(angle) * 76f).toFloat()
                        val py = cy - 190f + (sin(angle) * 44f).toFloat()
                        drawCircle(foliageCol, 42f + growth * 2f, Offset(px, py))
                    }
                    // Soft petals
                    repeat(teaSteam.coerceAtMost(8)) { i ->
                        drawCircle(Color.White.copy(alpha = 0.65f), 7f, Offset(cx - 70f + i * 24f, cy - 250f - (i % 3) * 18f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                blossomCols.forEachIndexed { idx, col ->
                    Surface(
                        modifier = Modifier.size(38.dp).clip(CircleShape).clickable { colorIdx = idx; joy += 1; cb.audio.play(SoundCue.TAP) },
                        color = col, shape = CircleShape
                    ) {}
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { growth = (growth + 1).coerceAtMost(7); teaSteam++; joy += 2; cb.audio.play(SoundCue.WATER) }, modifier = Modifier.weight(1f)) {
                    Text("Mist Leaves")
                }
                Button(onClick = { growth = (growth - 1).coerceAtLeast(2); joy += 1; cb.audio.play(SoundCue.PAPER) }, modifier = Modifier.weight(1f)) {
                    Text("Gentle Trim")
                }
            }
        }
    }
}

// 17 — FIREFLY JAR (Original Bonus #2)
@Composable
fun FireflyJarGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val freeFlies = remember {
        mutableStateListOf(
            Offset(0.2f, 0.25f), Offset(0.78f, 0.22f), Offset(0.32f, 0.44f),
            Offset(0.72f, 0.48f), Offset(0.5f, 0.18f), Offset(0.18f, 0.56f)
        )
    }
    var jarCount by remember { mutableIntStateOf(0) }
    var trail by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Brush or tap fireflies to tuck them into the glowing jar",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFF231F3D)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = { trail = emptyList() },
                                onDrag = { change, _ ->
                                    val pos = change.position
                                    trail = (trail + pos).takeLast(14)
                                    val nx = pos.x / size.width
                                    val ny = pos.y / size.height
                                    val idx = freeFlies.indexOfFirst { hypot(it.x - nx, it.y - ny) < 0.11f }
                                    if (idx >= 0) {
                                        freeFlies.removeAt(idx)
                                        jarCount++
                                        joy += 2
                                        cb.audio.play(SoundCue.SPARKLE)
                                    }
                                }
                            )
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                val nx = pos.x / size.width
                                val ny = pos.y / size.height
                                val idx = freeFlies.indexOfFirst { hypot(it.x - nx, it.y - ny) < 0.13f }
                                if (idx >= 0) {
                                    freeFlies.removeAt(idx)
                                    jarCount++
                                    joy += 2
                                    cb.audio.play(SoundCue.SPARKLE)
                                }
                            }
                        }
                ) {
                    // Glowing trail
                    for (i in 0 until trail.size - 1) {
                        drawLine(Color(0xFFFFEBA1).copy(alpha = i.toFloat() / trail.size), trail[i], trail[i + 1], strokeWidth = 10f, cap = StrokeCap.Round)
                    }
                    // Glass jar
                    val jx = size.width * 0.5f
                    val jy = size.height * 0.78f
                    drawRoundRect(
                        color = Color(0xFFFFEBA1).copy(alpha = (0.12f + jarCount * 0.06f).coerceAtMost(0.55f)),
                        topLeft = Offset(jx - 72f, jy - 84f),
                        size = Size(144f, 152f),
                        cornerRadius = CornerRadius(34f, 34f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.55f),
                        topLeft = Offset(jx - 72f, jy - 84f),
                        size = Size(144f, 152f),
                        cornerRadius = CornerRadius(34f, 34f),
                        style = Stroke(5f)
                    )
                    // Lid
                    drawRoundRect(Color(0xFFE3A66B), Offset(jx - 50f, jy - 104f), Size(100f, 24f), CornerRadius(10f, 10f))
                    // Caught sparkles inside jar
                    repeat(jarCount.coerceAtMost(12)) { i ->
                        val ox = jx - 42f + ((i * 37) % 84)
                        val oy = jy - 52f + ((i * 29) % 92)
                        drawCircle(Color(0xFFFFF4C2), 8f, Offset(ox, oy))
                    }
                    // Free fireflies
                    freeFlies.forEach { f ->
                        val p = Offset(f.x * size.width, f.y * size.height)
                        drawCircle(Color(0xFFFFEBA1).copy(alpha = 0.35f), 28f, p)
                        drawCircle(Color(0xFFFFF8D1), 11f, p)
                    }
                }
            }
            Button(
                onClick = {
                    freeFlies.clear()
                    repeat(6) { freeFlies.add(Offset(Random.nextFloat() * 0.74f + 0.13f, Random.nextFloat() * 0.48f + 0.12f)) }
                    cb.audio.play(SoundCue.CHIME)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Invite More Fireflies ($jarCount in jar)") }
        }
    }
}

// 18 — LANTERN DRIFT (Original Bonus #3)
@Composable
fun LanternDriftGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val wishes = listOf("Peace", "Joy", "Warmth", "Wonder", "Soft Rest")
    val tintCols = listOf(Color(0xFFFFD6BA), Color(0xFFFFC8DD), Color(0xFFFFEBA1), Color(0xFFD8C7FF))
    var colorIdx by remember { mutableIntStateOf(0) }
    var wishIdx by remember { mutableIntStateOf(0) }
    val lanterns = remember { mutableStateListOf<Triple<Offset, Color, String>>() }
    var joy by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            for (i in lanterns.indices.reversed()) {
                val (o, c, w) = lanterns[i]
                val ny = o.y - 0.006f
                if (ny < 0.08f) lanterns.removeAt(i) else lanterns[i] = Triple(Offset(o.x, ny), c, w)
            }
            delay(32L)
        }
    }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Pick a blessing & float warm lanterns downriver",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFF282D50)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(colorIdx, wishIdx) {
                            detectTapGestures { pos ->
                                val norm = Offset(pos.x / size.width, pos.y / size.height)
                                lanterns.add(Triple(norm, tintCols[colorIdx], wishes[wishIdx]))
                                joy += 2
                                cb.audio.play(SoundCue.CHIME)
                            }
                        }
                ) {
                    drawRect(Brush.verticalGradient(listOf(Color(0xFF1F2745), Color(0xFF3C3C6B))))
                    lanterns.forEach { (o, col, _) ->
                        val p = Offset(o.x * size.width, o.y * size.height)
                        // Reflection glow
                        drawOval(col.copy(alpha = 0.25f), Offset(p.x - 36f, p.y + 30f), Size(72f, 22f))
                        drawCircle(col.copy(alpha = 0.35f), 46f, p)
                        drawRoundRect(col, Offset(p.x - 24f, p.y - 30f), Size(48f, 56f), CornerRadius(14f, 14f))
                        drawCircle(Color(0xFFFFF8DC), 10f, p)
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(wishes.indices.toList()) { i ->
                    FilterChip(selected = wishIdx == i, onClick = { wishIdx = i; cb.audio.play(SoundCue.TAP) }, label = { Text(wishes[i]) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                tintCols.forEachIndexed { i, c ->
                    Surface(modifier = Modifier.size(36.dp).clip(CircleShape).clickable { colorIdx = i }, color = c, shape = CircleShape) {}
                }
                Button(
                    onClick = {
                        lanterns.add(Triple(Offset(Random.nextFloat() * 0.7f + 0.15f, 0.85f), tintCols[colorIdx], wishes[wishIdx]))
                        joy += 2
                        cb.audio.play(SoundCue.SPARKLE)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Release Lantern") }
            }
        }
    }
}

// 19 — PETAL KALEIDOSCOPE (Original Bonus #4)
@Composable
fun PetalKaleidoscopeGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val petalCols = listOf(Color(0xFFFFC8DD), Color(0xFFD8C7FF), Color(0xFFBDEED6), Color(0xFFFFEBA1), Color(0xFFBFE3FF))
    var colorIdx by remember { mutableIntStateOf(0) }
    val dots = remember { mutableStateListOf<Triple<Offset, Color, Float>>() }
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Tap anywhere to weave an 8-way mirrored flower mandala",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFFFF8FA)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(colorIdx) {
                            detectTapGestures { pos ->
                                val dx = pos.x - size.width / 2f
                                val dy = pos.y - size.height / 2f
                                dots.add(Triple(Offset(dx, dy), petalCols[colorIdx], 18f))
                                joy += 1
                                cb.audio.play(SoundCue.SPARKLE)
                            }
                        }
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawCircle(Color(0xFFF3ECFF).copy(alpha = 0.6f), minOf(cx, cy) * 0.88f, Offset(cx, cy))
                    dots.forEach { (delta, col, r) ->
                        for (k in 0 until 8) {
                            val angle = k * (PI / 4.0)
                            val rx = delta.x * cos(angle) - delta.y * sin(angle)
                            val ry = delta.x * sin(angle) + delta.y * cos(angle)
                            drawCircle(col.copy(alpha = 0.82f), r, Offset(cx + rx.toFloat(), cy + ry.toFloat()))
                        }
                    }
                    drawCircle(Color(0xFFFFEBA1), 22f, Offset(cx, cy))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                petalCols.forEachIndexed { idx, col ->
                    Surface(modifier = Modifier.size(36.dp).clip(CircleShape).clickable { colorIdx = idx }, color = col, shape = CircleShape) {}
                }
                Button(onClick = { dots.clear(); cb.audio.play(SoundCue.PAPER) }) { Text("Fresh Canvas") }
            }
        }
    }
}

// 20 — CLOUD STAMP POSTCARD (Original Bonus #5)
@Composable
fun CloudPostcardGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val stamps = listOf("Cloud" to Color(0xFFFFFFFF), "Star" to Color(0xFFFFEBA1), "Heart" to Color(0xFFFFB5C8), "Leaf" to Color(0xFFBDEED6))
    val bgWashed = listOf(Color(0xFFDCEEFF), Color(0xFFFFE6F0), Color(0xFFEEE6FF), Color(0xFFFFF4DC))
    var stampIdx by remember { mutableIntStateOf(1) }
    var bgIdx by remember { mutableIntStateOf(0) }
    val placed = remember { mutableStateListOf<Triple<Offset, String, Color>>() }
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Tap the postcard to stamp pastel sky keepsakes",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = bgWashed[bgIdx]) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(stampIdx) {
                            detectTapGestures { pos ->
                                val st = stamps[stampIdx]
                                placed.add(Triple(Offset(pos.x / size.width, pos.y / size.height), st.first, st.second))
                                joy += 1
                                cb.audio.play(SoundCue.POP)
                            }
                        }
                ) {
                    // Postcard dotted border
                    drawRoundRect(
                        Color.White.copy(alpha = 0.85f),
                        Offset(24f, 24f),
                        Size(size.width - 48f, size.height - 48f),
                        CornerRadius(28f, 28f),
                        style = Stroke(8f)
                    )
                    placed.forEach { (norm, kind, col) ->
                        val p = Offset(norm.x * size.width, norm.y * size.height)
                        when (kind) {
                            "Cloud" -> {
                                drawCircle(col, 26f, Offset(p.x - 20f, p.y))
                                drawCircle(col, 30f, p)
                                drawCircle(col, 26f, Offset(p.x + 20f, p.y))
                            }
                            "Heart" -> {
                                drawCircle(col, 18f, Offset(p.x - 12f, p.y - 6f))
                                drawCircle(col, 18f, Offset(p.x + 12f, p.y - 6f))
                                val tri = Path().apply { moveTo(p.x - 28f, p.y); lineTo(p.x, p.y + 30f); lineTo(p.x + 28f, p.y); close() }
                                drawPath(tri, col)
                            }
                            "Leaf" -> drawOval(col, Offset(p.x - 28f, p.y - 16f), Size(56f, 32f))
                            else -> drawCircle(col, 22f, p)
                        }
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(stamps.indices.toList()) { i ->
                    FilterChip(selected = stampIdx == i, onClick = { stampIdx = i; cb.audio.play(SoundCue.TAP) }, label = { Text(stamps[i].first) })
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { bgIdx = (bgIdx + 1) % bgWashed.size; cb.audio.play(SoundCue.PAPER) }, modifier = Modifier.weight(1f)) { Text("Sky Wash") }
                Button(onClick = { placed.clear(); cb.audio.play(SoundCue.TAP) }, modifier = Modifier.weight(1f)) { Text("Clear Card") }
            }
        }
    }
}
