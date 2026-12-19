package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.ProfileEntity
import com.example.data.model.CreatureMood
import com.example.data.model.UniverseCatalog
import com.example.ui.components.ClayCard
import com.example.ui.components.PastelSkyBackground
import com.example.ui.creatures.CreatureAvatar
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.StarGold
import com.example.ui.theme.paletteForId
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isReady: Boolean,
    onFinished: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "splash_float")
    val floatY by transition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float_y"
    )
    val mascot = UniverseCatalog.creatures.first()

    LaunchedEffect(isReady) {
        if (isReady) {
            delay(1450L)
            onFinished()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_universe_backdrop),
            contentDescription = "Pastel dreamy sky backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.08f), Color(0xFFF9EEFF).copy(alpha = 0.45f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .size(164.dp)
                    .graphicsLayer { translationY = floatY },
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.72f),
                border = BorderStroke(2.dp, Color.White)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CreatureAvatar(
                        creature = mascot,
                        size = 132.dp,
                        mood = CreatureMood.HAPPY
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "The Little Universe",
                style = MaterialTheme.typography.displayLarge,
                color = CocoaInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "A tiny universe where every little thing makes you smile.",
                style = MaterialTheme.typography.bodyLarge,
                color = CocoaInk.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onEnter: () -> Unit
) {
    val mochi = UniverseCatalog.creatureById("c_mochi_cloud") ?: UniverseCatalog.creatures.first()
    val star = UniverseCatalog.creatureById("c_star_pip") ?: UniverseCatalog.creatures.last()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_universe_backdrop),
            contentDescription = "Dreamy sky background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                        Text("25 Cozy Mini-Games • 10 Worlds • Offline", style = MaterialTheme.typography.labelMedium, color = CocoaInk)
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Welcome to\nThe Little Universe",
                    style = MaterialTheme.typography.displayLarge,
                    color = CocoaInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Made as a soft little pocket gift for peaceful pauses, giggles, and gentle play.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = CocoaInk.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }

            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.White.copy(alpha = 0.85f)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "Miniature floating island diorama",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CreatureAvatar(creature = mochi, size = 56.dp, mood = CreatureMood.HAPPY)
                        Text(
                            text = "No timers. No stress.\nJust tiny wonders.",
                            style = MaterialTheme.typography.titleSmall,
                            color = CocoaInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        CreatureAvatar(creature = star, size = 56.dp, mood = CreatureMood.EXCITED)
                    }
                }
            }

            Button(
                onClick = onEnter,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("welcome_continue_button"),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Choose Your Universe", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
fun ProfileSelectionScreen(
    profiles: List<ProfileEntity>,
    activeProfileId: String,
    canGoBack: Boolean,
    quietMode: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onSelectProfile: (String) -> Unit
) {
    PastelSkyBackground(quietMode = quietMode, reducedMotion = reducedMotion) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (canGoBack) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_select_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Whose little universe?", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Each space saves its own stars, friends, notes & themes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(profiles, key = { it.profileId }) { profile ->
                    val palette = paletteForId(profile.themeId)
                    val mascot = UniverseCatalog.creatureById(profile.mascotId) ?: UniverseCatalog.creatures.first()
                    val isSelected = profile.profileId == activeProfileId

                    ClayCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_card_${profile.profileId}"),
                        containerColor = if (quietMode) MaterialTheme.colorScheme.surfaceVariant else palette.backgroundTop.copy(alpha = 0.96f),
                        borderColor = if (isSelected) palette.primary else Color.White.copy(alpha = 0.85f),
                        onClick = { onSelectProfile(profile.profileId) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = if (quietMode) 0.14f else 0.88f),
                                modifier = Modifier.size(82.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CreatureAvatar(creature = mascot, size = 68.dp, mood = CreatureMood.HAPPY)
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = profile.subtitle.ifBlank { profile.welcomeMessage },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = palette.primarySoft.copy(alpha = 0.65f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                                            Text("${profile.totalStars} stars", style = MaterialTheme.typography.labelSmall, color = CocoaInk)
                                        }
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = palette.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CocoaInk,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open profile",
                                tint = palette.primary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))
        }
    }
}
