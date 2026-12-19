package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalProfilePalette
import com.example.ui.theme.StarGold
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun PastelSkyBackground(
    modifier: Modifier = Modifier,
    topColor: Color? = null,
    bottomColor: Color? = null,
    quietMode: Boolean = false,
    reducedMotion: Boolean = false,
    showFloatingStars: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalProfilePalette.current
    val cTop = when {
        quietMode -> MaterialTheme.colorScheme.background
        topColor != null -> topColor
        else -> palette.backgroundTop
    }
    val cBot = when {
        quietMode -> MaterialTheme.colorScheme.surface
        bottomColor != null -> bottomColor
        else -> palette.backgroundBottom
    }

    val drift = if (showFloatingStars && !reducedMotion) {
        val t = rememberInfiniteTransition(label = "sky_drift")
        val v by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "drift_phase"
        )
        v
    } else 0f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(cTop, cBot)))
    ) {
        if (showFloatingStars) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val starColor = if (quietMode) Color(0xFFFFEBA1).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.65f)
                val goldDot = Color(0xFFFFD875).copy(alpha = if (quietMode) 0.22f else 0.45f)
                val seeds = listOf(
                    0.12f to 0.14f, 0.85f to 0.11f, 0.28f to 0.24f, 0.72f to 0.28f,
                    0.09f to 0.42f, 0.91f to 0.46f, 0.46f to 0.18f, 0.62f to 0.62f,
                    0.18f to 0.74f, 0.82f to 0.78f, 0.36f to 0.86f, 0.54f to 0.40f
                )
                seeds.forEachIndexed { idx, (sx, sy) ->
                    val phase = drift * 2f * PI.toFloat() + idx * 0.9f
                    val ox = sx * w + sin(phase) * 10f
                    val oy = sy * h + sin(phase * 0.7f + idx) * 14f
                    val radius = if (idx % 3 == 0) 6f else 3.5f
                    drawCircle(
                        color = if (idx % 2 == 0) starColor else goldDot,
                        radius = radius,
                        center = Offset(ox, oy)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
    borderColor: Color = Color.White.copy(alpha = 0.75f),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0xFF9F84C4).copy(alpha = 0.16f),
                spotColor = Color(0xFF9F84C4).copy(alpha = 0.16f)
            )
            .clip(RoundedCornerShape(24.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        content()
    }
}

@Composable
fun StarPill(
    stars: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Stars",
                tint = StarGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stars.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

data class UniverseTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val universeBottomTabs = listOf(
    UniverseTabItem("hub", "Universe", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_hub"),
    UniverseTabItem("world_map", "Worlds", Icons.Rounded.Public, Icons.Outlined.Public, "tab_worlds"),
    UniverseTabItem("games", "Games", Icons.Rounded.GridView, Icons.Outlined.GridView, "tab_games"),
    UniverseTabItem("creatures", "Album", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "tab_creatures"),
    UniverseTabItem("notes", "Notes", Icons.Rounded.Mail, Icons.Outlined.MailOutline, "tab_notes")
)

@Composable
fun UniverseBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = Color(0xFF7D659E).copy(alpha = 0.2f),
                    spotColor = Color(0xFF7D659E).copy(alpha = 0.2f)
                ),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                universeBottomTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val pillColor = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(pillColor)
                            .clickable { onSelect(tab.route) }
                            .padding(vertical = 8.dp)
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingBurstOverlay(
    trigger: Int,
    color: Color = StarGold,
    modifier: Modifier = Modifier
) {
    if (trigger <= 0) return
    val t = rememberInfiniteTransition(label = "burst_anim")
    val pulse by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        for (i in 0 until 8) {
            val angle = i * (2.0 * PI / 8.0)
            val dist = 30f + pulse * 140f
            val x = cx + (kotlin.math.cos(angle) * dist).toFloat()
            val y = cy + (kotlin.math.sin(angle) * dist).toFloat()
            drawCircle(
                color = color.copy(alpha = (1f - pulse).coerceIn(0f, 1f) * 0.7f),
                radius = 7f * (1f - pulse * 0.5f),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onAction() },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}
