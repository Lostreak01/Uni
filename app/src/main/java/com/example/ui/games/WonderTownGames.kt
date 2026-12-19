package com.example.ui.games

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SoundCue
import com.example.data.model.CreatureAccessory
import com.example.data.model.CreatureMood
import com.example.data.model.MiniGameDefinition
import com.example.data.model.UniverseCatalog
import com.example.ui.components.ClayCard
import com.example.ui.creatures.CreatureAvatar
import kotlinx.coroutines.delay

// 10 — SNAIL SPA
@Composable
fun SnailSpaGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val shellColors = listOf(Color(0xFFD8C7FF), Color(0xFFFFC8DD), Color(0xFFBDEED6), Color(0xFFFFD6BA), Color(0xFFBFE3FF))
    val accs = listOf(CreatureAccessory.LEAF, CreatureAccessory.BOW, CreatureAccessory.HALO, CreatureAccessory.CROWN)
    var shellIdx by remember { mutableIntStateOf(0) }
    var accIdx by remember { mutableIntStateOf(0) }
    var mistCount by remember { mutableIntStateOf(0) }
    var joy by remember { mutableIntStateOf(0) }
    val snail = UniverseCatalog.creatureById("c_shelly_snail") ?: UniverseCatalog.creatures.first()

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Paint shells, add blossoms & mist Taro softly",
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
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        repeat(mistCount.coerceAtMost(14)) { i ->
                            val rx = ((i * 73) % 85 + 8) / 100f * size.width
                            val ry = ((i * 41) % 65 + 15) / 100f * size.height
                            drawCircle(Color(0xFFBFE3FF).copy(alpha = 0.65f), 10f, Offset(rx, ry))
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CreatureAvatar(
                            creature = snail.copy(primaryColor = shellColors[shellIdx]),
                            size = 148.dp,
                            mood = if (mistCount > 0) CreatureMood.HAPPY else CreatureMood.IDLE,
                            accessory = accs[accIdx],
                            onTap = { joy += 1; cb.audio.play(SoundCue.CHIME) }
                        )
                        Text("Spa Glow: $mistCount dewdrops", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                shellColors.forEachIndexed { idx, col ->
                    Surface(
                        modifier = Modifier.size(38.dp).clip(CircleShape).clickable { shellIdx = idx; joy += 1; cb.audio.play(SoundCue.TAP) },
                        color = col, shape = CircleShape
                    ) {}
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(accs.indices.toList()) { i ->
                    FilterChip(selected = accIdx == i, onClick = { accIdx = i; joy += 1; cb.audio.play(SoundCue.SPARKLE) }, label = { Text(accs[i].label) })
                }
            }
            Button(
                onClick = { mistCount++; joy += 2; cb.audio.play(SoundCue.WATER) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Gentle Dew Mist ✦") }
        }
    }
}

// 12 — TINY TRAIN OF DREAMS
@Composable
fun TinyTrainGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val stops = listOf("Cloud Stop", "Tea Bridge", "Lantern Cove", "Star Terminal")
    var trainX by remember { mutableFloatStateOf(0.15f) }
    var running by remember { mutableStateOf(true) }
    var stopIdx by remember { mutableIntStateOf(0) }
    var joy by remember { mutableIntStateOf(0) }
    val conductor = UniverseCatalog.creatureById("c_chuchu_train") ?: UniverseCatalog.creatures.first()

    LaunchedEffect(running) {
        while (running) {
            trainX += 0.008f
            if (trainX > 0.92f) {
                trainX = 0.08f
                stopIdx = (stopIdx + 1) % stops.size
                joy += 1
                cb.audio.play(SoundCue.TRAIN_BELL)
            }
            delay(32L)
        }
    }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Now approaching: ${stops[stopIdx]}",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFFFF8E8)) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val ty = size.height * 0.65f
                        drawLine(Color(0xFF9C7E5E), Offset(0f, ty + 18f), Offset(size.width, ty + 18f), strokeWidth = 10f)
                        for (i in 0..16) {
                            val sx = i * (size.width / 16f)
                            drawLine(Color(0xFFC5A888), Offset(sx, ty + 10f), Offset(sx, ty + 28f), strokeWidth = 6f)
                        }
                        val tx = trainX * size.width
                        // Puff clouds
                        drawCircle(Color.White.copy(alpha = 0.85f), 22f, Offset(tx - 16f, ty - 90f))
                        drawCircle(Color.White.copy(alpha = 0.72f), 16f, Offset(tx - 46f, ty - 115f))
                        // Engine & car
                        drawRect(Color(0xFF7CA7E8), Offset(tx - 40f, ty - 48f), Size(86f, 52f))
                        drawRect(Color(0xFFFFC8DD), Offset(tx - 120f, ty - 38f), Size(68f, 42f))
                        drawCircle(Color(0xFF423650), 14f, Offset(tx - 18f, ty + 8f))
                        drawCircle(Color(0xFF423650), 14f, Offset(tx + 24f, ty + 8f))
                        drawCircle(Color(0xFF423650), 12f, Offset(tx - 88f, ty + 8f))
                    }
                    Column(modifier = Modifier.align(Alignment.TopCenter).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        CreatureAvatar(creature = conductor, size = 86.dp, mood = CreatureMood.HAPPY)
                        Text(stops[stopIdx], style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { running = !running; cb.audio.play(SoundCue.TAP) }, modifier = Modifier.weight(1f)) {
                    Text(if (running) "Pause Train" else "Chug Ahead")
                }
                Button(
                    onClick = { joy += 2; stopIdx = (stopIdx + 1) % stops.size; cb.audio.play(SoundCue.TRAIN_BELL) },
                    modifier = Modifier.weight(1f)
                ) { Text("Ring Bell ♪") }
            }
        }
    }
}

// 13 — SLEEPYHEADS
@Composable
fun SleepyheadsGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val blanketCols = listOf(Color(0xFFD8C7FF), Color(0xFFFFC8DD), Color(0xFFBFE3FF), Color(0xFFBDEED6))
    var blanketIdx by remember { mutableIntStateOf(0) }
    var lampBrightness by remember { mutableFloatStateOf(0.8f) }
    var tuckedIn by remember { mutableStateOf(false) }
    var joy by remember { mutableIntStateOf(0) }
    val bear = UniverseCatalog.creatureById("c_dozy_bear") ?: UniverseCatalog.creatures.first()

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = if (tuckedIn) "Sweet dreams, Dozy..." else "Dim the lamp, pick a quilt & tuck Dozy in",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            ClayCard(
                modifier = Modifier.fillMaxWidth().weight(1f),
                containerColor = Color(0xFF282040).copy(alpha = (1f - lampBrightness * 0.55f).coerceIn(0.28f, 0.96f))
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CreatureAvatar(creature = bear, size = 128.dp, mood = if (tuckedIn) CreatureMood.SLEEPY else CreatureMood.IDLE)
                        Surface(
                            shape = CircleShape,
                            color = blanketCols[blanketIdx],
                            modifier = Modifier.size(width = 180.dp, height = 56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (tuckedIn) "Zzz... cozy & safe" else "Ready for bed", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Nightlight Glow", style = MaterialTheme.typography.labelLarge)
            Slider(value = lampBrightness, onValueChange = { lampBrightness = it }, valueRange = 0f..1f)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                blanketCols.forEachIndexed { i, c ->
                    Surface(
                        modifier = Modifier.size(38.dp).clip(CircleShape).clickable { blanketIdx = i; joy += 1; cb.audio.play(SoundCue.FLUFF) },
                        color = c, shape = CircleShape
                    ) {}
                }
            }
            Button(
                onClick = { tuckedIn = !tuckedIn; joy += 2; cb.audio.play(SoundCue.LULLABY) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (tuckedIn) "Wake Gently" else "Tuck In & Play Lullaby") }
        }
    }
}

// 14 — RAINMAKER'S POCKET
@Composable
fun RainmakersPocketGame(game: MiniGameDefinition, cb: GameCallbacks) {
    var rainOn by remember { mutableStateOf(true) }
    var snowOn by remember { mutableStateOf(false) }
    var rainbowOn by remember { mutableStateOf(true) }
    var sunsetVal by remember { mutableFloatStateOf(0.25f) }
    var phase by remember { mutableFloatStateOf(0f) }
    var joy by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            phase += 0.04f
            delay(32L)
        }
    }

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Blend rain, snow, rainbows & warm sunsets",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val topCol = Color(
                        red = 0.72f + sunsetVal * 0.25f,
                        green = 0.88f - sunsetVal * 0.14f,
                        blue = 0.98f - sunsetVal * 0.28f
                    )
                    val botCol = Color(0xFFFFF1E6)
                    drawRect(Brush.verticalGradient(listOf(topCol, botCol)))

                    if (rainbowOn) {
                        val rainbowCols = listOf(Color(0xFFFFB5C8), Color(0xFFFFDAB2), Color(0xFFFFF2A6), Color(0xFFBDEED6), Color(0xFFBFE3FF), Color(0xFFD8C7FF))
                        rainbowCols.forEachIndexed { i, rc ->
                            drawArc(
                                color = rc.copy(alpha = 0.7f),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(size.width * 0.12f + i * 16f, size.height * 0.25f + i * 16f),
                                size = Size(size.width * 0.76f - i * 32f, size.height * 0.76f - i * 32f),
                                style = Stroke(14f)
                            )
                        }
                    }
                    if (rainOn) {
                        for (i in 0 until 24) {
                            val rx = ((i * 53) % 100) / 100f * size.width
                            val ry = ((phase * 260f + i * 71f) % size.height)
                            drawLine(Color(0xFF6FAEE0).copy(alpha = 0.65f), Offset(rx, ry), Offset(rx - 4f, ry + 26f), strokeWidth = 4f)
                        }
                    }
                    if (snowOn) {
                        for (i in 0 until 20) {
                            val sx = ((i * 61) % 100) / 100f * size.width
                            val sy = ((phase * 95f + i * 83f) % size.height)
                            drawCircle(Color.White.copy(alpha = 0.9f), 7f, Offset(sx, sy))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = rainOn, onClick = { rainOn = !rainOn; joy += 1; cb.audio.play(SoundCue.RAIN) }, label = { Text("Rain") }, modifier = Modifier.weight(1f))
                FilterChip(selected = snowOn, onClick = { snowOn = !snowOn; joy += 1; cb.audio.play(SoundCue.SPARKLE) }, label = { Text("Snow") }, modifier = Modifier.weight(1f))
                FilterChip(selected = rainbowOn, onClick = { rainbowOn = !rainbowOn; joy += 1; cb.audio.play(SoundCue.CHIME) }, label = { Text("Rainbow") }, modifier = Modifier.weight(1f))
            }
            Text("Sunset Warmth", style = MaterialTheme.typography.labelLarge)
            Slider(value = sunsetVal, onValueChange = { sunsetVal = it }, valueRange = 0f..1f)
        }
    }
}

// 15 — THE LITTLE ODDITY SHOP
@Composable
fun OddityShopGame(game: MiniGameDefinition, cb: GameCallbacks) {
    val curios = listOf("Star Vial", "Shell Bell", "Cloud Tea", "Paper Key", "Honey Acorn", "Moon Lamp")
    val recipes = mapOf(
        setOf("Star Vial", "Cloud Tea") to "A steaming constellation mug that giggles softly!",
        setOf("Shell Bell", "Moon Lamp") to "A glowing tide-chime that hums ocean lullabies!",
        setOf("Paper Key", "Honey Acorn") to "A secret wooden music box filled with butterflies!"
    )
    var pickA by remember { mutableStateOf<String?>(null) }
    var pickB by remember { mutableStateOf<String?>(null) }
    var resultText by remember { mutableStateOf("Choose 2 curious items to blend in the globe") }
    var joy by remember { mutableIntStateOf(0) }
    val moth = UniverseCatalog.creatureById("c_moth_muse") ?: UniverseCatalog.creatures.first()

    MiniGameShell(
        game = game,
        sessionPoints = joy,
        hint = "Combine two unusual curios for a tiny miracle",
        isFavorite = cb.isFavorite,
        isMuted = cb.isMuted,
        quietMode = cb.quietMode,
        onBack = cb.onBack,
        onToggleFavorite = cb.onToggleFavorite,
        onToggleMute = cb.onToggleMute,
        onSaveStars = cb.onSaveStars
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            ClayCard(modifier = Modifier.fillMaxWidth().weight(1f), containerColor = Color(0xFFF3ECFF)) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CreatureAvatar(creature = moth, size = 108.dp, mood = if (pickA != null && pickB != null) CreatureMood.EXCITED else CreatureMood.IDLE)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("${pickA ?: "?"}  +  ${pickB ?: "?"}", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(resultText, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            curios.chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { item ->
                        val selected = item == pickA || item == pickB
                        FilterChip(
                            selected = selected,
                            onClick = {
                                when {
                                    pickA == null -> pickA = item
                                    pickB == null && pickA != item -> pickB = item
                                    else -> { pickA = item; pickB = null }
                                }
                                cb.audio.play(SoundCue.TAP)
                            },
                            label = { Text(item, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    val a = pickA
                    val b = pickB
                    if (a != null && b != null) {
                        resultText = recipes[setOf(a, b)] ?: "Sparkling dust swirls! You invented a tiny $a-$b charm!"
                        joy += 3
                        cb.audio.play(SoundCue.DISCOVERY)
                    } else {
                        resultText = "Pick two different curios first."
                        cb.audio.play(SoundCue.TAP)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Swirl & Discover ✨") }
        }
    }
}
