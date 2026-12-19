package com.example.ui.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SoundCue
import com.example.data.model.CreatureMood
import com.example.data.model.MiniGameDefinition
import com.example.data.model.UniverseCatalog
import com.example.ui.components.ClayCard
import com.example.ui.creatures.CreatureAvatar

// 03 — MOONCAKE BAKERY
@Composable
fun MooncakeBakeryGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val ingredients = listOf("Honey" to Color(0xFFFFD699), "Matcha" to Color(0xFFBDEED6), "Sakura" to Color(0xFFFFC8DD), "Moonberry" to Color(0xFFD8C7FF), "Cocoa" to Color(0xFFD7B59C))
    val toppings = listOf("Gold Star", "Pearl Dew", "Blossom", "Crescent")
    var chosenFill by remember { mutableIntStateOf(0) }
    var chosenTopping by remember { mutableIntStateOf(0) }
    var baked by remember { mutableStateOf(false) }
    var joy by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("Pick a filling & bake a mooncake for Yuzu!") }
    val kitty = UniverseCatalog.creatureById("c_yuzu_moon") ?: UniverseCatalog.creatures.first()

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = statusText,
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFFFF4E6)) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    CreatureAvatar(creature = kitty, size = 86.dp, mood = if (baked) CreatureMood.EXCITED else CreatureMood.HAPPY)
                    Canvas(modifier = Modifier.size(168.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val crust = if (baked) Color(0xFFE3A66B) else ingredients[chosenFill].second
                        // Scalloped mooncake ring
                        for (i in 0 until 12) {
                            val a = i * (Math.PI * 2 / 12)
                            drawCircle(crust, 30f, Offset(cx + (Math.cos(a) * 52).toFloat(), cy + (Math.sin(a) * 52).toFloat()))
                        }
                        drawCircle(crust, 58f, Offset(cx, cy))
                        drawCircle(ingredients[chosenFill].second, 38f, Offset(cx, cy))
                        // Topping dot motif
                        val topCol = if (chosenTopping == 0) Color(0xFFFFEBA1) else Color.White.copy(alpha = 0.9f)
                        drawCircle(topCol, 14f, Offset(cx, cy))
                    }
                    Text(
                        text = if (baked) "Warm ${ingredients[chosenFill].first} Mooncake • ${toppings[chosenTopping]}!" else "Raw ${ingredients[chosenFill].first} Dough",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ingredients.indices.toList()) { i ->
                    FilterChip(
                        selected = chosenFill == i,
                        onClick = { chosenFill = i; baked = false; cb.audio.play(SoundCue.TAP) },
                        label = { Text(ingredients[i].first) }
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(toppings.indices.toList()) { i ->
                    FilterChip(
                        selected = chosenTopping == i,
                        onClick = { chosenTopping = i; cb.audio.play(SoundCue.SPARKLE) },
                        label = { Text(toppings[i]) }
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        baked = true
                        joy += 2
                        statusText = "Golden & fragrant! Ready to serve."
                        cb.audio.play(SoundCue.CHIME)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Bake Cake") }
                Button(
                    onClick = {
                        if (baked) {
                            joy += 3
                            baked = false
                            statusText = "Yuzu loved every crumb! Bake another?"
                            cb.audio.play(SoundCue.DISCOVERY)
                        } else {
                            statusText = "Bake the cake first so it turns warm!"
                            cb.audio.play(SoundCue.TAP)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Serve Yuzu") }
            }
        }
    }
}

// 04 — BLOB ORCHESTRA
@Composable
fun BlobOrchestraGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val notes = listOf(261.63, 329.63, 392.00, 440.00, 523.25, 659.25)
    val names = listOf("Boba", "Pudding", "Mochi", "Pip", "Taro", "Fizz")
    val cols = listOf(Color(0xFFFFC8DD), Color(0xFFFFEBA1), Color(0xFFBDEED6), Color(0xFFBFE3FF), Color(0xFFD8C7FF), Color(0xFFFFD6BA))
    val active = remember { mutableStateListOf(false, false, false, false, false, false) }
    val baseBlob = UniverseCatalog.creatureById("c_boba_blob") ?: UniverseCatalog.creatures.first()
    var joy by remember { mutableIntStateOf(0) }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Tap squishy blobs to conduct a silly orchestra",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                names.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEachIndexed { colIdx, label ->
                            val idx = rowIdx * 2 + colIdx
                            ClayCard(
                                modifier = Modifier.weight(1f).fillMaxSize(),
                                containerColor = if (active[idx]) cols[idx] else cols[idx].copy(alpha = 0.55f),
                                onClick = {
                                    active[idx] = !active[idx]
                                    joy += 1
                                    cb.audio.playNote(notes[idx], 380)
                                    cb.audio.gentleHaptic(10L)
                                }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    CreatureAvatar(
                                        creature = baseBlob.copy(primaryColor = cols[idx]),
                                        size = 76.dp,
                                        mood = if (active[idx]) CreatureMood.EXCITED else CreatureMood.HAPPY
                                    )
                                    Text(label, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    joy += 2
                    notes.forEachIndexed { i, f -> if (active[i] || i % 2 == 0) cb.audio.playNote(f, 450) }
                    cb.audio.play(SoundCue.BOING)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Bounce All Together! ♪") }
        }
    }
}

// 05 — MUSHROOM MAIL
@Composable
fun MushroomMailGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val letters = listOf(
        "Thank you for pausing to rest today.",
        "Fern found a tiny acorn shaped like a heart.",
        "Warm chamomile tea is waiting under the red cap.",
        "You delivered kindness across the whole forest!"
    )
    // 3x3 path puzzle where tapping flips path stones until all 3 center row tiles align
    val rotSteps = remember { mutableStateListOf(1, 0, 1, 0, 1, 0, 1, 0, 1) }
    var deliveredCount by remember { mutableIntStateOf(0) }
    var joy by remember { mutableIntStateOf(0) }
    val solved = (rotSteps[3] % 2 == 0 && rotSteps[4] % 2 == 0 && rotSteps[5] % 2 == 0)
    var letterText by remember { mutableStateOf("Tap the middle row mossy tiles straight to deliver!") }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = letterText,
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                for (r in 0 until 3) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 5.dp)) {
                        for (c in 0 until 3) {
                            val idx = r * 3 + c
                            val horizontal = rotSteps[idx] % 2 == 0
                            Surface(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        rotSteps[idx] = (rotSteps[idx] + 1) % 2
                                        joy += 1
                                        cb.audio.play(SoundCue.PAPER)
                                    },
                                color = if (r == 1 && horizontal) Color(0xFFBDEED6) else Color(0xFFE7F5EC)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    rotate(if (horizontal) 0f else 90f) {
                                        drawRoundRect(
                                            color = Color(0xFF9AC9A9),
                                            topLeft = Offset(0f, size.height * 0.36f),
                                            size = Size(size.width, size.height * 0.28f),
                                            cornerRadius = CornerRadius(12f, 12f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (solved) {
                    ClayCard(containerColor = Color(0xFFFFF4DC)) {
                        Text(
                            text = "✉️ “${letters[deliveredCount % letters.size]}”",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            Button(
                onClick = {
                    if (solved) {
                        deliveredCount++
                        joy += 4
                        letterText = "Secret letter #$deliveredCount unlocked!"
                        cb.audio.play(SoundCue.DISCOVERY)
                    }
                    rotSteps[3] = 1; rotSteps[4] = 0; rotSteps[5] = 1
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (solved) "Collect & Next Letter" else "Shuffle Path") }
        }
    }
}

// 08 — PAPER PLANET
@Composable
fun PaperPlanetGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val shapes = listOf("Crane", "Heart", "Star", "Sailboat")
    val colors = listOf(Color(0xFFFFC8DD), Color(0xFFD8C7FF), Color(0xFFBFE3FF), Color(0xFFFFEBA1))
    var selectedShape by remember { mutableIntStateOf(0) }
    var selectedColor by remember { mutableIntStateOf(0) }
    var foldStep by remember { mutableIntStateOf(0) }
    var joy by remember { mutableIntStateOf(0) }
    val foldScale by animateFloatAsState(targetValue = 1f - (foldStep * 0.06f), label = "fold_s")

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Tap Fold to crease your origami creation (${foldStep}/3)",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFFFF5F8)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(210.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val s = size.width * 0.36f * foldScale
                        val col = colors[selectedColor]
                        if (foldStep < 3) {
                            drawRect(col, Offset(cx - s, cy - s), Size(s * 2, s * 2))
                            drawLine(Color.White.copy(alpha = 0.8f), Offset(cx - s, cy - s), Offset(cx + s, cy + s), strokeWidth = 5f)
                            if (foldStep >= 1) {
                                drawLine(Color.White.copy(alpha = 0.8f), Offset(cx + s, cy - s), Offset(cx - s, cy + s), strokeWidth = 5f)
                            }
                            if (foldStep >= 2) {
                                drawLine(Color.White.copy(alpha = 0.9f), Offset(cx, cy - s), Offset(cx, cy + s), strokeWidth = 6f)
                            }
                        } else {
                            // Completed origami diamond / crane wings
                            val wingL = Path().apply { moveTo(cx, cy); lineTo(cx - 165f, cy - 60f); lineTo(cx - 40f, cy + 75f); close() }
                            val wingR = Path().apply { moveTo(cx, cy); lineTo(cx + 165f, cy - 60f); lineTo(cx + 40f, cy + 75f); close() }
                            val diamond = Path().apply { moveTo(cx, cy - 125f); lineTo(cx + 90f, cy); lineTo(cx, cy + 110f); lineTo(cx - 90f, cy); close() }
                            drawPath(wingL, col.copy(alpha = 0.78f))
                            drawPath(wingR, col.copy(alpha = 0.78f))
                            drawPath(diamond, col)
                        }
                    }
                    if (foldStep == 3) {
                        Text(
                            text = "✨ ${shapes[selectedShape]} Complete!",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shapes.indices.toList()) { i ->
                    FilterChip(selected = selectedShape == i, onClick = { selectedShape = i; foldStep = 0; cb.audio.play(SoundCue.PAPER) }, label = { Text(shapes[i]) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                colors.forEachIndexed { i, c ->
                    Surface(
                        modifier = Modifier.size(38.dp).clip(CircleShape).clickable { selectedColor = i; cb.audio.play(SoundCue.TAP) },
                        color = c, shape = CircleShape
                    ) {}
                }
                Button(
                    onClick = {
                        if (foldStep < 3) {
                            foldStep++
                            joy += 1
                            cb.audio.play(if (foldStep == 3) SoundCue.DISCOVERY else SoundCue.PAPER)
                        } else {
                            foldStep = 0
                            cb.audio.play(SoundCue.TAP)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (foldStep < 3) "Fold Crease" else "New Sheet") }
            }
        }
    }
}

// 09 — PUFFBALL DELIVERY
@Composable
fun PuffballDeliveryGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val islands = listOf("Cotton Gate", "Mint Meadow", "Honey Bridge", "Starlight Post")
    var parcelIdx by remember { mutableIntStateOf(0) }
    var delivered by remember { mutableIntStateOf(0) }
    var joy by remember { mutableIntStateOf(0) }
    val sheep = UniverseCatalog.creatureById("c_puff_wool") ?: UniverseCatalog.creatures.first()
    val xPos by animateFloatAsState(targetValue = parcelIdx / 3f, label = "puff_x")

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Tap wind buttons to glide Nori between floating islands",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFEDF6FF)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        for (i in 0 until 4) {
                            val ix = size.width * (0.14f + i * 0.24f)
                            val iy = size.height * 0.65f
                            drawOval(Color(0xFFFFFFFF), Offset(ix - 54f, iy - 18f), Size(108f, 44f))
                            drawOval(if (i == parcelIdx) Color(0xFFFFEBA1) else Color(0xFFBDEED6), Offset(ix - 40f, iy - 26f), Size(80f, 30f))
                        }
                        val sx = size.width * (0.14f + xPos * 0.72f)
                        val sy = size.height * 0.44f
                        drawCircle(Color(0xFFFFC8DD), 24f, Offset(sx, sy + 28f))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.TopCenter).padding(top = 24.dp)) {
                        CreatureAvatar(creature = sheep, size = 104.dp, mood = CreatureMood.HAPPY)
                        Text("Arrived at ${islands[parcelIdx]}", style = MaterialTheme.typography.headlineMedium)
                        Text("Parcels delivered: $delivered", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { if (parcelIdx > 0) { parcelIdx--; cb.audio.play(SoundCue.FLUFF) } }, modifier = Modifier.weight(1f)) { Text("← Breeze") }
                Button(onClick = { delivered++; joy += 2; cb.audio.play(SoundCue.SPARKLE) }, modifier = Modifier.weight(1f)) { Text("Drop Gift") }
                Button(onClick = { if (parcelIdx < 3) { parcelIdx++; cb.audio.play(SoundCue.FLUFF) } }, modifier = Modifier.weight(1f)) { Text("Breeze →") }
            }
        }
    }
}
