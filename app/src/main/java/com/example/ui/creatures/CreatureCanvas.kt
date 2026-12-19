package com.example.ui.creatures

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CreatureAccessory
import com.example.data.model.CreatureDefinition
import com.example.data.model.CreatureMood
import com.example.data.model.CreatureSpecies
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders any of the 20 original creatures with expressive faces, blinking,
 * gentle bobbing, squishy tap bounce, and optional cute accessories.
 */
@Composable
fun CreatureAvatar(
    creature: CreatureDefinition,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    mood: CreatureMood = CreatureMood.IDLE,
    accessory: CreatureAccessory = CreatureAccessory.NONE,
    animate: Boolean = true,
    onTap: (() -> Unit)? = null
) {
    var squished by remember { mutableStateOf(false) }
    var blink by remember { mutableStateOf(false) }

    val scaleX by animateFloatAsState(
        targetValue = if (squished) 1.16f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "creature_sx"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (squished) 0.84f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "creature_sy"
    )

    LaunchedEffect(squished) {
        if (squished) {
            delay(170)
            squished = false
        }
    }

    LaunchedEffect(animate, creature.id) {
        if (!animate) return@LaunchedEffect
        val offsetDelay = (creature.id.hashCode().rem(1900).let { if (it < 0) -it else it }).toLong()
        delay(1200L + offsetDelay)
        while (true) {
            blink = true
            delay(150L)
            blink = false
            delay(2800L + (offsetDelay / 2L))
        }
    }

    val bobY = if (animate) {
        val transition = rememberInfiniteTransition(label = "creature_bob")
        val value by transition.animateFloat(
            initialValue = -0.035f,
            targetValue = 0.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bob_y"
        )
        value
    } else 0f

    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (onTap != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) {
            squished = true
            onTap()
        }
    } else Modifier

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "${creature.name}, ${creature.title}" }
            .then(clickModifier)
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * 0.54f
        val r = minOf(w, h) * 0.34f

        // Soft drop shadow
        drawOval(
            color = Color(0xFF423650).copy(alpha = 0.12f),
            topLeft = Offset(cx - r * 0.85f, h * 0.84f),
            size = Size(r * 1.7f, h * 0.09f)
        )

        translate(top = bobY * h) {
            scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset(cx, h * 0.84f)) {
                drawSpeciesBody(creature, cx, cy, r)
                drawFace(cx, cy + r * 0.04f, r, mood, blink || mood == CreatureMood.SLEEPY)
                drawAccessory(accessory, cx, cy, r, creature.accentColor)
            }
        }
    }
}

private fun DrawScope.drawSpeciesBody(
    creature: CreatureDefinition,
    cx: Float,
    cy: Float,
    r: Float
) {
    val primary = creature.primaryColor
    val secondary = creature.secondaryColor
    val accent = creature.accentColor
    val outline = Color(0xFF4A3D58).copy(alpha = 0.18f)

    when (creature.species) {
        CreatureSpecies.CLOUD_BUNNY -> {
            // Ears
            drawOval(primary, Offset(cx - r * 0.58f, cy - r * 1.45f), Size(r * 0.42f, r * 0.9f))
            drawOval(secondary, Offset(cx - r * 0.48f, cy - r * 1.32f), Size(r * 0.22f, r * 0.62f))
            drawOval(primary, Offset(cx + r * 0.16f, cy - r * 1.45f), Size(r * 0.42f, r * 0.9f))
            drawOval(secondary, Offset(cx + r * 0.26f, cy - r * 1.32f), Size(r * 0.22f, r * 0.62f))
            // Fluffy puffs
            drawCircle(primary, r * 0.62f, Offset(cx - r * 0.52f, cy + r * 0.12f))
            drawCircle(primary, r * 0.62f, Offset(cx + r * 0.52f, cy + r * 0.12f))
            drawCircle(primary, r * 0.88f, Offset(cx, cy))
            drawCircle(outline, r * 0.88f, Offset(cx, cy), style = Stroke(r * 0.05f))
        }
        CreatureSpecies.JELLY_BELL -> {
            // Tentacles
            for (i in -2..2) {
                val tx = cx + i * r * 0.28f
                val path = Path().apply {
                    moveTo(tx, cy + r * 0.35f)
                    quadraticTo(tx + r * 0.16f, cy + r * 0.65f, tx - r * 0.06f, cy + r * 0.96f)
                }
                drawPath(path, secondary, style = Stroke(r * 0.14f, cap = StrokeCap.Round))
            }
            // Bell dome
            drawArc(
                color = primary,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 0.92f, cy - r * 0.88f),
                size = Size(r * 1.84f, r * 1.76f)
            )
            drawRoundRect(
                color = primary,
                topLeft = Offset(cx - r * 0.92f, cy - r * 0.05f),
                size = Size(r * 1.84f, r * 0.45f),
                cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
            )
            drawCircle(Color.White.copy(alpha = 0.55f), r * 0.18f, Offset(cx - r * 0.42f, cy - r * 0.4f))
        }
        CreatureSpecies.MOON_KITTY, CreatureSpecies.STAR_FOXY, CreatureSpecies.PETAL_MOUSE -> {
            val leftEar = Path().apply {
                moveTo(cx - r * 0.72f, cy - r * 0.32f)
                lineTo(cx - r * 0.84f, cy - r * 1.05f)
                lineTo(cx - r * 0.20f, cy - r * 0.68f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(cx + r * 0.72f, cy - r * 0.32f)
                lineTo(cx + r * 0.84f, cy - r * 1.05f)
                lineTo(cx + r * 0.20f, cy - r * 0.68f)
                close()
            }
            drawPath(leftEar, primary)
            drawPath(rightEar, primary)
            drawCircle(secondary, r * 0.18f, Offset(cx - r * 0.58f, cy - r * 0.68f))
            drawCircle(secondary, r * 0.18f, Offset(cx + r * 0.58f, cy - r * 0.68f))
            drawOval(primary, Offset(cx - r * 0.92f, cy - r * 0.74f), Size(r * 1.84f, r * 1.56f))
            // Belly patch
            drawOval(secondary.copy(alpha = 0.55f), Offset(cx - r * 0.46f, cy + r * 0.28f), Size(r * 0.92f, r * 0.46f))
            drawOval(outline, Offset(cx - r * 0.92f, cy - r * 0.74f), Size(r * 1.84f, r * 1.56f), style = Stroke(r * 0.05f))
        }
        CreatureSpecies.BUBBLE_FISH, CreatureSpecies.LANTERN_KOI -> {
            val tail = Path().apply {
                moveTo(cx + r * 0.68f, cy)
                lineTo(cx + r * 1.15f, cy - r * 0.45f)
                lineTo(cx + r * 1.15f, cy + r * 0.45f)
                close()
            }
            drawPath(tail, accent)
            drawOval(primary, Offset(cx - r * 0.92f, cy - r * 0.68f), Size(r * 1.68f, r * 1.36f))
            drawCircle(Color.White.copy(alpha = 0.6f), r * 0.16f, Offset(cx - r * 0.45f, cy - r * 0.35f))
            drawCircle(secondary, r * 0.25f, Offset(cx + r * 0.25f, cy + r * 0.1f))
        }
        CreatureSpecies.PAPER_CRANE -> {
            val leftWing = Path().apply {
                moveTo(cx, cy + r * 0.1f)
                lineTo(cx - r * 1.18f, cy - r * 0.58f)
                lineTo(cx - r * 0.52f, cy + r * 0.45f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(cx, cy + r * 0.1f)
                lineTo(cx + r * 1.18f, cy - r * 0.58f)
                lineTo(cx + r * 0.52f, cy + r * 0.45f)
                close()
            }
            drawPath(leftWing, secondary)
            drawPath(rightWing, secondary)
            val body = Path().apply {
                moveTo(cx, cy - r * 0.85f)
                lineTo(cx + r * 0.72f, cy + r * 0.15f)
                lineTo(cx, cy + r * 0.78f)
                lineTo(cx - r * 0.72f, cy + r * 0.15f)
                close()
            }
            drawPath(body, primary)
            drawPath(body, outline, style = Stroke(r * 0.06f))
        }
        CreatureSpecies.MUSHROOM_OWL, CreatureSpecies.DEW_CHICK -> {
            // Tuft / wings
            drawOval(accent, Offset(cx - r * 1.02f, cy - r * 0.08f), Size(r * 0.5f, r * 0.66f))
            drawOval(accent, Offset(cx + r * 0.52f, cy - r * 0.08f), Size(r * 0.5f, r * 0.66f))
            drawOval(primary, Offset(cx - r * 0.84f, cy - r * 0.78f), Size(r * 1.68f, r * 1.62f))
            drawOval(secondary, Offset(cx - r * 0.55f, cy + r * 0.08f), Size(r * 1.1f, r * 0.62f))
            // Tiny cap / crown tuft
            drawCircle(accent, r * 0.22f, Offset(cx, cy - r * 0.86f))
        }
        CreatureSpecies.SNAIL_DROP, CreatureSpecies.PEBBLE_TURTLE -> {
            // Shell behind
            drawCircle(primary, r * 0.72f, Offset(cx - r * 0.22f, cy - r * 0.1f))
            drawCircle(secondary, r * 0.46f, Offset(cx - r * 0.22f, cy - r * 0.1f), style = Stroke(r * 0.12f))
            drawRoundRect(
                color = secondary,
                topLeft = Offset(cx - r * 0.88f, cy + r * 0.28f),
                size = Size(r * 1.76f, r * 0.52f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
            )
            drawCircle(secondary, r * 0.48f, Offset(cx + r * 0.5f, cy + r * 0.05f))
        }
        CreatureSpecies.RAIN_FROG, CreatureSpecies.BONSAI_SPRITE -> {
            // Frog eye bumps
            drawCircle(primary, r * 0.34f, Offset(cx - r * 0.48f, cy - r * 0.62f))
            drawCircle(primary, r * 0.34f, Offset(cx + r * 0.48f, cy - r * 0.62f))
            drawOval(primary, Offset(cx - r * 0.92f, cy - r * 0.66f), Size(r * 1.84f, r * 1.48f))
            drawOval(secondary, Offset(cx - r * 0.56f, cy + r * 0.16f), Size(r * 1.12f, r * 0.56f))
        }
        CreatureSpecies.ODDITY_MOTH, CreatureSpecies.FIREFLY_BEE -> {
            rotate(-18f, Offset(cx - r * 0.48f, cy)) {
                drawOval(secondary.copy(alpha = 0.85f), Offset(cx - r * 1.15f, cy - r * 0.52f), Size(r * 0.88f, r * 0.72f))
            }
            rotate(18f, Offset(cx + r * 0.48f, cy)) {
                drawOval(secondary.copy(alpha = 0.85f), Offset(cx + r * 0.27f, cy - r * 0.52f), Size(r * 0.88f, r * 0.72f))
            }
            drawOval(primary, Offset(cx - r * 0.74f, cy - r * 0.74f), Size(r * 1.48f, r * 1.48f))
            drawLine(accent, Offset(cx - r * 0.24f, cy - r * 0.72f), Offset(cx - r * 0.42f, cy - r * 1.05f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
            drawLine(accent, Offset(cx + r * 0.24f, cy - r * 0.72f), Offset(cx + r * 0.42f, cy - r * 1.05f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
        }
        else -> {
            // Round cozy puff / bear / sheep / mochi blob
            if (creature.species == CreatureSpecies.SLEEPY_BEAR || creature.species == CreatureSpecies.DREAM_TRAINER) {
                drawCircle(primary, r * 0.34f, Offset(cx - r * 0.58f, cy - r * 0.65f))
                drawCircle(primary, r * 0.34f, Offset(cx + r * 0.58f, cy - r * 0.65f))
                drawCircle(secondary, r * 0.19f, Offset(cx - r * 0.58f, cy - r * 0.65f))
                drawCircle(secondary, r * 0.19f, Offset(cx + r * 0.58f, cy - r * 0.65f))
            }
            if (creature.species == CreatureSpecies.PUFF_SHEEP) {
                for (i in 0 until 8) {
                    val ang = i * (2f * PI / 8f).toFloat()
                    drawCircle(primary, r * 0.45f, Offset(cx + cos(ang) * r * 0.6f, cy + sin(ang) * r * 0.52f))
                }
            }
            drawOval(primary, Offset(cx - r * 0.92f, cy - r * 0.72f), Size(r * 1.84f, r * 1.54f))
            drawCircle(Color.White.copy(alpha = 0.45f), r * 0.22f, Offset(cx - r * 0.38f, cy - r * 0.38f))
            drawOval(outline, Offset(cx - r * 0.92f, cy - r * 0.72f), Size(r * 1.84f, r * 1.54f), style = Stroke(r * 0.05f))
        }
    }
}

private fun DrawScope.drawFace(
    cx: Float,
    cy: Float,
    r: Float,
    mood: CreatureMood,
    eyesClosed: Boolean
) {
    val ink = Color(0xFF423650)
    val blush = Color(0xFFFF9AB8).copy(alpha = 0.58f)
    val eyeX = r * 0.34f
    val eyeY = cy - r * 0.06f

    // Rosy cheeks
    drawOval(blush, Offset(cx - r * 0.62f, cy + r * 0.06f), Size(r * 0.30f, r * 0.18f))
    drawOval(blush, Offset(cx + r * 0.32f, cy + r * 0.06f), Size(r * 0.30f, r * 0.18f))

    if (eyesClosed || mood == CreatureMood.HAPPY) {
        val curveDir = if (mood == CreatureMood.HAPPY) -r * 0.14f else r * 0.08f
        listOf(-eyeX, eyeX).forEach { dx ->
            val p = Path().apply {
                moveTo(cx + dx - r * 0.12f, eyeY)
                quadraticTo(cx + dx, eyeY + curveDir, cx + dx + r * 0.12f, eyeY)
            }
            drawPath(p, ink, style = Stroke(r * 0.08f, cap = StrokeCap.Round))
        }
    } else {
        listOf(-eyeX, eyeX).forEach { dx ->
            drawCircle(ink, r * 0.115f, Offset(cx + dx, eyeY))
            drawCircle(Color.White, r * 0.045f, Offset(cx + dx - r * 0.04f, eyeY - r * 0.04f))
        }
    }

    // Mouth
    when (mood) {
        CreatureMood.EXCITED -> {
            drawArc(
                color = Color(0xFFE582AC),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 0.14f, cy + r * 0.04f),
                size = Size(r * 0.28f, r * 0.22f)
            )
        }
        CreatureMood.SLEEPY -> {
            drawCircle(ink.copy(alpha = 0.7f), r * 0.055f, Offset(cx, cy + r * 0.16f))
        }
        else -> {
            val mouth = Path().apply {
                moveTo(cx - r * 0.12f, cy + r * 0.12f)
                quadraticTo(cx, cy + r * 0.24f, cx + r * 0.12f, cy + r * 0.12f)
            }
            drawPath(mouth, ink, style = Stroke(r * 0.07f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawAccessory(
    accessory: CreatureAccessory,
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color
) {
    when (accessory) {
        CreatureAccessory.NONE -> Unit
        CreatureAccessory.BOW -> {
            val bx = cx + r * 0.42f
            val by = cy - r * 0.72f
            drawOval(Color(0xFFFF8FB7), Offset(bx - r * 0.3f, by - r * 0.16f), Size(r * 0.3f, r * 0.26f))
            drawOval(Color(0xFFFF8FB7), Offset(bx, by - r * 0.16f), Size(r * 0.3f, r * 0.26f))
            drawCircle(Color(0xFFFFD8E8), r * 0.09f, Offset(bx, by - r * 0.03f))
        }
        CreatureAccessory.HALO -> {
            drawOval(
                color = Color(0xFFFFD966),
                topLeft = Offset(cx - r * 0.48f, cy - r * 1.18f),
                size = Size(r * 0.96f, r * 0.26f),
                style = Stroke(r * 0.11f)
            )
        }
        CreatureAccessory.LEAF -> {
            val stem = Path().apply {
                moveTo(cx, cy - r * 0.75f)
                quadraticTo(cx + r * 0.05f, cy - r * 1.05f, cx + r * 0.2f, cy - r * 1.12f)
            }
            drawPath(stem, Color(0xFF4F9A72), style = Stroke(r * 0.07f, cap = StrokeCap.Round))
            drawOval(Color(0xFF7FD1A0), Offset(cx + r * 0.08f, cy - r * 1.24f), Size(r * 0.48f, r * 0.26f))
        }
        CreatureAccessory.CROWN -> {
            val crown = Path().apply {
                moveTo(cx - r * 0.36f, cy - r * 0.72f)
                lineTo(cx - r * 0.38f, cy - r * 1.12f)
                lineTo(cx - r * 0.14f, cy - r * 0.9f)
                lineTo(cx, cy - r * 1.22f)
                lineTo(cx + r * 0.14f, cy - r * 0.9f)
                lineTo(cx + r * 0.38f, cy - r * 1.12f)
                lineTo(cx + r * 0.36f, cy - r * 0.72f)
                close()
            }
            drawPath(crown, Color(0xFFFFD45E))
            drawCircle(Color(0xFFFF9AB8), r * 0.08f, Offset(cx, cy - r * 0.88f))
        }
        CreatureAccessory.GLASSES -> {
            val glassColor = Color(0xFF5A4B6C)
            drawCircle(glassColor, r * 0.23f, Offset(cx - r * 0.34f, cy - r * 0.02f), style = Stroke(r * 0.07f))
            drawCircle(glassColor, r * 0.23f, Offset(cx + r * 0.34f, cy - r * 0.02f), style = Stroke(r * 0.07f))
            drawLine(glassColor, Offset(cx - r * 0.11f, cy - r * 0.02f), Offset(cx + r * 0.11f, cy - r * 0.02f), strokeWidth = r * 0.06f)
        }
        CreatureAccessory.SCARF -> {
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - r * 0.66f, cy + r * 0.38f),
                size = Size(r * 1.32f, r * 0.26f),
                cornerRadius = CornerRadius(r * 0.13f, r * 0.13f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx + r * 0.24f, cy + r * 0.5f),
                size = Size(r * 0.26f, r * 0.38f),
                cornerRadius = CornerRadius(r * 0.1f, r * 0.1f)
            )
        }
        CreatureAccessory.BERET -> {
            drawOval(Color(0xFFB58AE0), Offset(cx - r * 0.64f, cy - r * 1.06f), Size(r * 1.18f, r * 0.44f))
            drawCircle(Color(0xFFB58AE0), r * 0.1f, Offset(cx - r * 0.04f, cy - r * 1.1f))
        }
    }
}

fun accessoryFromId(id: String): CreatureAccessory =
    CreatureAccessory.entries.firstOrNull { it.id == id } ?: CreatureAccessory.NONE
