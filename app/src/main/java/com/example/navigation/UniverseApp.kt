package com.example.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.SoundCue
import com.example.data.model.UniverseCatalog
import com.example.ui.components.UniverseBottomBar
import com.example.ui.games.BlobOrchestraGame
import com.example.ui.games.BubblePlanetGame
import com.example.ui.games.CloudCuddlerGame
import com.example.ui.games.CloudPostcardGame
import com.example.ui.games.DewdropHarpGame
import com.example.ui.games.FireflyJarGame
import com.example.ui.games.FishyDreamsGame
import com.example.ui.games.GameCallbacks
import com.example.ui.games.JellyfishLullabyGame
import com.example.ui.games.LanternDriftGame
import com.example.ui.games.MooncakeBakeryGame
import com.example.ui.games.MossTerrariumGame
import com.example.ui.games.MushroomMailGame
import com.example.ui.games.OddityShopGame
import com.example.ui.games.PaperPlanetGame
import com.example.ui.games.PebbleBalanceGame
import com.example.ui.games.PetalKaleidoscopeGame
import com.example.ui.games.PillowFortGame
import com.example.ui.games.PuffballDeliveryGame
import com.example.ui.games.RainmakersPocketGame
import com.example.ui.games.SleepyheadsGame
import com.example.ui.games.SnailSpaGame
import com.example.ui.games.StarSweeperGame
import com.example.ui.games.TeacupBonsaiGame
import com.example.ui.games.TinyTrainGame
import com.example.ui.games.WindchimeTerraceGame
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.CreatureAlbumScreen
import com.example.ui.screens.DecorationCollectionScreen
import com.example.ui.screens.GamesCatalogScreen
import com.example.ui.screens.InteractiveWorldMapScreen
import com.example.ui.screens.LittleNotesScreen
import com.example.ui.screens.PlayerProfileScreen
import com.example.ui.screens.ProfileSelectionScreen
import com.example.ui.screens.SaveBackupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.UniverseHubScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.LittleUniverseTheme
import com.example.viewmodel.UniverseViewModel

@Composable
fun UniverseApp(viewModel: UniverseViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val gameProgress by viewModel.gameProgress.collectAsStateWithLifecycle()
    val creatures by viewModel.creatures.collectAsStateWithLifecycle()
    val decorations by viewModel.decorations.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val snapshots by viewModel.snapshots.collectAsStateWithLifecycle()
    val surpriseGreeting by viewModel.surpriseMessage.collectAsStateWithLifecycle()
    val isReady by viewModel.isReady.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navController = rememberNavController()
    val navEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navEntry?.destination?.route ?: "splash"

    val bottomTabRoutes = setOf("hub", "world_map", "games", "creatures", "notes")
    val showBottomBar = currentRoute in bottomTabRoutes

    LittleUniverseTheme(
        themeId = activeProfile?.themeId ?: "cotton_candy",
        quietMode = settings.quietMode
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = "splash",
                modifier = Modifier.fillMaxSize()
            ) {
                composable("splash") {
                    SplashScreen(
                        isReady = isReady,
                        onFinished = {
                            if (settings.hasSeenWelcome) {
                                navController.navigate("hub") { popUpTo("splash") { inclusive = true } }
                            } else {
                                navController.navigate("welcome") { popUpTo("splash") { inclusive = true } }
                            }
                        }
                    )
                }

                composable("welcome") {
                    WelcomeScreen(
                        onEnter = {
                            viewModel.markWelcomeSeen()
                            navController.navigate("profiles") { popUpTo("welcome") { inclusive = true } }
                        }
                    )
                }

                composable("profiles") {
                    ProfileSelectionScreen(
                        profiles = profiles,
                        activeProfileId = settings.activeProfileId,
                        canGoBack = settings.hasSeenWelcome && navController.previousBackStackEntry != null,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onBack = { navController.popBackStack() },
                        onSelectProfile = { pid ->
                            viewModel.selectProfile(pid)
                            navController.navigate("hub") {
                                popUpTo("profiles") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable("hub") {
                    UniverseHubScreen(
                        profile = activeProfile,
                        gameProgress = gameProgress,
                        creatures = creatures,
                        decorations = decorations,
                        surpriseGreeting = surpriseGreeting,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onOpenGame = { gid -> navController.navigate("game/$gid") },
                        onOpenWorldMap = { navController.navigate("world_map") { launchSingleTop = true } },
                        onOpenGamesCatalog = { navController.navigate("games") { launchSingleTop = true } },
                        onOpenProfileSwitch = { navController.navigate("profiles") },
                        onOpenProfile = { navController.navigate("player_profile") },
                        onOpenSettings = { navController.navigate("settings") },
                        onOpenDecorations = { navController.navigate("decorations") },
                        onOpenAchievements = { navController.navigate("achievements") },
                        onOpenBackups = { navController.navigate("backups") },
                        onPetMascot = {
                            viewModel.audio.play(SoundCue.SPARKLE)
                            viewModel.refreshSurpriseGreeting()
                        }
                    )
                }

                composable("world_map") {
                    InteractiveWorldMapScreen(
                        gameProgress = gameProgress,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onOpenGame = { gid -> navController.navigate("game/$gid") }
                    )
                }

                composable("games") {
                    GamesCatalogScreen(
                        gameProgress = gameProgress,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onOpenGame = { gid -> navController.navigate("game/$gid") },
                        onToggleFavorite = { gid -> viewModel.toggleFavoriteGame(gid) }
                    )
                }

                composable("creatures") {
                    CreatureAlbumScreen(
                        creatures = creatures,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onCustomizeCreature = { cid, acc, nick, delta ->
                            viewModel.customizeCreature(cid, acc, nick, delta)
                        },
                        onOpenGame = { gid -> navController.navigate("game/$gid") }
                    )
                }

                composable("notes") {
                    LittleNotesScreen(
                        notes = notes,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onAddNote = { msg, colIdx -> viewModel.addNote(msg, colIdx) },
                        onToggleFavorite = { id, cur -> viewModel.toggleNoteFavorite(id, cur) },
                        onDeleteNote = { id -> viewModel.deleteNote(id) }
                    )
                }

                composable("decorations") {
                    DecorationCollectionScreen(
                        decorations = decorations,
                        totalStars = activeProfile?.totalStars ?: 0,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onBack = { navController.popBackStack() },
                        onTogglePlaced = { id -> viewModel.toggleDecoration(id) }
                    )
                }

                composable("achievements") {
                    AchievementsScreen(
                        achievements = achievements,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("player_profile") {
                    PlayerProfileScreen(
                        profile = activeProfile,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onBack = { navController.popBackStack() },
                        onSaveProfile = { name, welcome, themeId, mascotId ->
                            viewModel.updateProfileMeta(name, welcome, themeId, mascotId)
                        },
                        onOpenSwitchProfile = { navController.navigate("profiles") },
                        onOpenBackups = { navController.navigate("backups") }
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onMasterVolume = viewModel::setMasterVolume,
                        onMusicVolume = viewModel::setMusicVolume,
                        onSfxVolume = viewModel::setSfxVolume,
                        onMuteChange = viewModel::setMuted,
                        onQuietModeChange = viewModel::setQuietMode,
                        onHapticsChange = viewModel::setHaptics,
                        onReducedMotionChange = viewModel::setReducedMotion,
                        onTestSound = { viewModel.audio.play(SoundCue.DISCOVERY) }
                    )
                }

                composable("backups") {
                    SaveBackupScreen(
                        activeProfileName = activeProfile?.displayName ?: "this profile",
                        lastAutoSaveAt = settings.lastAutoSaveAt,
                        snapshots = snapshots,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion,
                        onBack = { navController.popBackStack() },
                        onCreateSnapshot = viewModel::createSnapshot,
                        onRestoreSnapshot = viewModel::restoreSnapshot,
                        onDeleteSnapshot = viewModel::deleteSnapshot,
                        onExportJson = { viewModel.exportSaveJson() },
                        onImportJson = viewModel::importSaveJson,
                        onResetActiveProfile = viewModel::resetActiveProfile,
                        onResetAll = viewModel::resetAll
                    )
                }

                composable(
                    route = "game/{gameId}",
                    arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val gameId = backStackEntry.arguments?.getString("gameId") ?: "cloud_cuddler"
                    val gameDef = UniverseCatalog.gameById(gameId) ?: UniverseCatalog.miniGames.first()
                    val gp = gameProgress.firstOrNull { it.gameId == gameDef.id }

                    val cb = GameCallbacks(
                        audio = viewModel.audio,
                        onSaveStars = { score, stars ->
                            viewModel.recordGameReward(gameDef.id, score, stars)
                        },
                        onBack = { navController.popBackStack() },
                        onToggleFavorite = { viewModel.toggleFavoriteGame(gameDef.id) },
                        onToggleMute = { viewModel.setMuted(!settings.isMuted) },
                        isFavorite = gp?.isFavorite == true,
                        isMuted = settings.isMuted,
                        quietMode = settings.quietMode,
                        reducedMotion = settings.reducedMotion
                    )

                    when (gameDef.id) {
                        "cloud_cuddler" -> CloudCuddlerGame(gameDef, cb)
                        "jellyfish_lullaby" -> JellyfishLullabyGame(gameDef, cb)
                        "mooncake_bakery" -> MooncakeBakeryGame(gameDef, cb)
                        "blob_orchestra" -> BlobOrchestraGame(gameDef, cb)
                        "mushroom_mail" -> MushroomMailGame(gameDef, cb)
                        "star_sweeper" -> StarSweeperGame(gameDef, cb)
                        "fishy_dreams" -> FishyDreamsGame(gameDef, cb)
                        "paper_planet" -> PaperPlanetGame(gameDef, cb)
                        "puffball_delivery" -> PuffballDeliveryGame(gameDef, cb)
                        "snail_spa" -> SnailSpaGame(gameDef, cb)
                        "bubble_planet" -> BubblePlanetGame(gameDef, cb)
                        "tiny_train" -> TinyTrainGame(gameDef, cb)
                        "sleepyheads" -> SleepyheadsGame(gameDef, cb)
                        "rainmakers_pocket" -> RainmakersPocketGame(gameDef, cb)
                        "oddity_shop" -> OddityShopGame(gameDef, cb)
                        "teacup_bonsai" -> TeacupBonsaiGame(gameDef, cb)
                        "firefly_jar" -> FireflyJarGame(gameDef, cb)
                        "lantern_drift" -> LanternDriftGame(gameDef, cb)
                        "petal_kaleidoscope" -> PetalKaleidoscopeGame(gameDef, cb)
                        "cloud_postcard" -> CloudPostcardGame(gameDef, cb)
                        "pebble_balance" -> PebbleBalanceGame(gameDef, cb)
                        "windchime_terrace" -> WindchimeTerraceGame(gameDef, cb)
                        "moss_terrarium" -> MossTerrariumGame(gameDef, cb)
                        "pillow_fort" -> PillowFortGame(gameDef, cb)
                        "dewdrop_harp" -> DewdropHarpGame(gameDef, cb)
                        else -> CloudCuddlerGame(gameDef, cb)
                    }
                }
            }

            if (showBottomBar) {
                UniverseBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { target ->
                        if (target != currentRoute) {
                            navController.navigate(target) {
                                popUpTo("hub") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp, start = 16.dp, end = 16.dp)
            )
        }
    }
}
