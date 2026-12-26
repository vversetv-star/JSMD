package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.audio.MusicTrack
import com.example.data.model.AdventureMission
import com.example.data.model.ExtendedCatalog
import com.example.data.model.HeroId
import com.example.data.model.JnspCatalog
import com.example.data.model.LibraryHero
import com.example.data.model.TemplateKind
import com.example.ui.components.LocalSoundEngine
import com.example.ui.drawing.DrawingVersion
import com.example.ui.screens.CharacterStudioScreen
import com.example.ui.screens.CreateHeroScreen
import com.example.ui.screens.DrawingStudioScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HeroDetailScreen
import com.example.ui.screens.HeroesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IntroSplashScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SecretHeroScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoLessonsScreen
import com.example.ui.screens.WorldDetailScreen
import com.example.ui.screens.WorldsScreen
import com.example.ui.screens.YoutubeChannelScreen
import com.example.ui.theme.CosmicBackground
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextSecondary

object Routes {
    const val HOME = "home"
    const val DRAW = "draw"
    const val HEROES = "heroes"
    const val HERO_DETAIL = "hero_detail"
    const val WORLDS = "worlds"
    const val WORLD_DETAIL = "world_detail"
    const val GALLERY = "gallery"
    const val STUDIO_3D = "studio_3d"
    const val MISSIONS = "missions"
    const val SETTINGS = "settings"
    const val QUIZ = "quiz"
    const val CREATE_HERO = "create_hero"
    const val SECRET_HERO = "secret_hero"
    const val VIDEO_LESSONS = "video_lessons"
    const val CHANNEL = "channel"
    const val SUPERPOWER_ARENA = "superpower_arena"
    const val FUSION_LAB = "fusion_lab"
    const val MINI_GAMES = "mini_games"
    const val ACHIEVEMENTS = "achievements"
    const val OWNER_ADMIN = "owner_admin"
}

private data class BottomNavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomDestinations = listOf(
    BottomNavDest(Routes.HOME, "HOME", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavDest(Routes.DRAW, "DRAW", Icons.Filled.Brush, Icons.Outlined.Brush),
    BottomNavDest(Routes.HEROES, "HEROES", Icons.Filled.Groups, Icons.Outlined.Groups),
    BottomNavDest(Routes.WORLDS, "WORLDS", Icons.Filled.Public, Icons.Outlined.Public),
    BottomNavDest(Routes.GALLERY, "GALLERY", Icons.Filled.Collections, Icons.Outlined.Collections)
)

private fun launchConfigForHero(hero: LibraryHero, version: DrawingVersion): DrawLaunchConfig {
    val fallbackHeroId = hero.linkedHeroId ?: HeroId.BLUE_MASTER
    val preMadeBwRes = hero.sketchOutlineRes ?: hero.outlineRes
    val usePreMadeOutline =
        version == DrawingVersion.COLORING_BW &&
            hero.customImagePath.isNullOrBlank() &&
            preMadeBwRes != null

    return when {
        usePreMadeOutline -> DrawLaunchConfig(
            heroId = fallbackHeroId,
            worldId = JnspCatalog.hero(fallbackHeroId).signatureWorldId,
            template = TemplateKind.FULL_BODY,
            overrideTitle = "${hero.name} Coloring Page",
            overrideHeroKey = hero.id,
            overrideSourceDrawableRes = preMadeBwRes,
            overrideSourceFilePath = null,
            overrideVersion = DrawingVersion.COLORING_BW,
            overrideForceOutline = true,
            overrideIsPreMadeOutline = true,
            referenceSketchRes = hero.sketchRes,
            startInDrawReferenceMode = false
        )
        !hero.customImagePath.isNullOrBlank() || hero.portraitRes != null -> DrawLaunchConfig(
            heroId = fallbackHeroId,
            worldId = JnspCatalog.hero(fallbackHeroId).signatureWorldId,
            template = TemplateKind.FULL_BODY,
            overrideTitle = "${hero.name} • ${version.shortLabel}",
            overrideHeroKey = hero.id,
            overrideSourceDrawableRes = hero.portraitRes,
            overrideSourceFilePath = hero.customImagePath,
            overrideVersion = version,
            overrideForceOutline = true,
            overrideIsPreMadeOutline = false,
            referenceSketchRes = hero.sketchRes,
            startInDrawReferenceMode = false
        )
        else -> DrawLaunchConfig(
            heroId = fallbackHeroId,
            worldId = JnspCatalog.hero(fallbackHeroId).signatureWorldId,
            template = TemplateKind.FULL_BODY,
            overrideTitle = hero.name,
            overrideHeroKey = hero.id,
            overrideForceOutline = false,
            referenceSketchRes = hero.sketchRes,
            startInDrawReferenceMode = false
        )
    }
}

private fun launchDrawConfigForHero(hero: LibraryHero): DrawLaunchConfig {
    val fallbackHeroId = hero.linkedHeroId ?: HeroId.BLUE_MASTER
    val refRes = hero.sketchRes ?: hero.portraitRes
    return DrawLaunchConfig(
        heroId = fallbackHeroId,
        worldId = JnspCatalog.hero(fallbackHeroId).signatureWorldId,
        template = TemplateKind.FULL_BODY,
        overrideTitle = "Draw ${hero.name}",
        overrideHeroKey = hero.id,
        overrideForceOutline = false,
        overrideIsPreMadeOutline = false,
        referenceSketchRes = refRes,
        startInDrawReferenceMode = refRes != null
    )
}

@Composable
fun JsmdApp(viewModel: JsmdViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawLaunch by viewModel.drawLaunch.collectAsStateWithLifecycle()
    val studioHeroId by viewModel.studioHeroId.collectAsStateWithLifecycle()
    val studioStartCustomize by viewModel.studioStartCustomize.collectAsStateWithLifecycle()
    val selectedHeroDetailId by viewModel.selectedHeroDetailId.collectAsStateWithLifecycle()
    val selectedWorldDetailId by viewModel.selectedWorldDetailId.collectAsStateWithLifecycle()
    val showTutorial by viewModel.showTutorialDialog.collectAsStateWithLifecycle()
    val introDone by viewModel.introDone.collectAsStateWithLifecycle()
    var missionReward by remember { mutableStateOf<AdventureMission?>(null) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.HEROES, Routes.WORLDS, Routes.GALLERY)

    var lastRoute by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(introDone, currentRoute) {
        if (!introDone) {
            viewModel.soundEngine.setMusicTrack(MusicTrack.NONE)
            lastRoute = null
            return@LaunchedEffect
        }
        val targetTrack = when (currentRoute) {
            Routes.HOME -> MusicTrack.HOME
            Routes.SECRET_HERO -> MusicTrack.SECRET
            Routes.DRAW -> MusicTrack.STUDIO
            Routes.HEROES,
            Routes.HERO_DETAIL,
            Routes.WORLDS,
            Routes.WORLD_DETAIL,
            Routes.QUIZ,
            Routes.MISSIONS,
            Routes.STUDIO_3D,
            Routes.CREATE_HERO,
            Routes.VIDEO_LESSONS,
            Routes.GALLERY,
            Routes.CHANNEL,
            Routes.SETTINGS,
            Routes.SUPERPOWER_ARENA,
            Routes.FUSION_LAB,
            Routes.MINI_GAMES,
            Routes.ACHIEVEMENTS,
            Routes.OWNER_ADMIN -> MusicTrack.ADVENTURE
            else -> MusicTrack.HOME
        }
        viewModel.soundEngine.setMusicTrack(targetTrack)
        if (lastRoute != null && lastRoute != currentRoute) {
            viewModel.soundEngine.playTransition()
        }
        lastRoute = currentRoute
    }

    CompositionLocalProvider(LocalSoundEngine provides viewModel.soundEngine) {
        if (!introDone) {
            IntroSplashScreen(onFinished = {
                viewModel.soundEngine.playTransition()
                viewModel.finishIntro()
            })
            return@CompositionLocalProvider
        }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is JsmdEvent.Toast -> snackbarHostState.showSnackbar(event.message)
                is JsmdEvent.LaunchShare -> {
                    context.startActivity(Intent.createChooser(event.intent, "Share JSMD Artwork"))
                }
                is JsmdEvent.MissionReward -> missionReward = event.mission
            }
        }
    }

    fun navigateTopLevel(route: String) {
        viewModel.soundEngine.playClick()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CosmicBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CosmicSurface,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = CosmicSurface.copy(alpha = 0.96f),
                    contentColor = Color.White,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    bottomDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (dest.route == Routes.DRAW) {
                                    viewModel.prepareDraw(DrawLaunchConfig())
                                    navController.navigate(Routes.DRAW)
                                } else {
                                    navigateTopLevel(dest.route)
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = {
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = MechaCyan,
                                indicatorColor = ElectricBlue.copy(alpha = 0.35f),
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    heroes = uiState.libraryHeroes,
                    totalStars = uiState.totalStars,
                    savedArtCount = uiState.artworks.size,
                    savedFusionsCount = uiState.savedFusions.size,
                    completedMissions = uiState.completedMissionIds.size,
                    soundEnabled = uiState.settings.soundEffectsEnabled,
                    musicEnabled = uiState.settings.backgroundMusicEnabled,
                    animationsEnabled = uiState.settings.animationsEnabled,
                    reducedMotion = uiState.settings.reducedMotion,
                    secretHeroUnlocked = uiState.settings.secretHeroUnlocked,
                    onToggleSound = { viewModel.toggleSfx(!uiState.settings.soundEffectsEnabled) },
                    onToggleMusic = { viewModel.toggleMusic(!uiState.settings.backgroundMusicEnabled) },
                    onOpenTutorial = { viewModel.openTutorial() },
                    onStartDrawing = {
                        viewModel.prepareDraw(DrawLaunchConfig())
                        navController.navigate(Routes.DRAW)
                    },
                    onOpenColoringStudio = {
                        val blue = uiState.libraryHeroes.firstOrNull { it.id == "blue_master" }
                        viewModel.prepareDraw(
                            if (blue != null) launchConfigForHero(blue, DrawingVersion.COLORING_BW)
                            else DrawLaunchConfig(overrideForceOutline = true, overrideVersion = DrawingVersion.COLORING_BW)
                        )
                        navController.navigate(Routes.DRAW)
                    },
                    onOpenHeroes = { navigateTopLevel(Routes.HEROES) },
                    onOpenSuperpowerArena = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.SUPERPOWER_ARENA)
                    },
                    onOpenFusionLab = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.FUSION_LAB)
                    },
                    onOpenMiniGames = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.MINI_GAMES)
                    },
                    onOpenAchievements = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.ACHIEVEMENTS)
                    },
                    onOpenOwnerAdmin = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.OWNER_ADMIN)
                    },
                    onOpenQuiz = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.QUIZ)
                    },
                    onOpenCreateHero = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.CREATE_HERO)
                    },
                    onOpen3DStudio = { heroId ->
                        viewModel.prepare3DStudio(heroId, customize = false)
                        navController.navigate(Routes.STUDIO_3D)
                    },
                    onOpenWorlds = { navigateTopLevel(Routes.WORLDS) },
                    onOpenMagicArt = {
                        viewModel.prepareDraw(
                            DrawLaunchConfig(
                                heroId = HeroId.DARK_WARRIOR,
                                worldId = "rainbow_art",
                                template = TemplateKind.ACTION_POSE,
                                isMagicMode = true
                            )
                        )
                        navController.navigate(Routes.DRAW)
                    },
                    onOpenMissions = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.MISSIONS)
                    },
                    onOpenGallery = { navigateTopLevel(Routes.GALLERY) },
                    onOpenSecretHero = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.SECRET_HERO)
                    },
                    onOpenVideoLessons = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.VIDEO_LESSONS)
                    },
                    onOpenChannel = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.CHANNEL)
                    },
                    onOpenSettings = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.SETTINGS)
                    },
                    onOpenHeroDetail = { hero ->
                        viewModel.selectHeroDetail(hero.id)
                        navController.navigate(Routes.HERO_DETAIL)
                    }
                )
            }

            composable(Routes.HEROES) {
                HeroesScreen(
                    heroes = uiState.libraryHeroes,
                    secretUnlocked = uiState.settings.secretHeroUnlocked,
                    onOpenHeroDetail = { hero ->
                        viewModel.selectHeroDetail(hero.id)
                        navController.navigate(Routes.HERO_DETAIL)
                    },
                    onDrawHero = { hero ->
                        viewModel.prepareDraw(launchDrawConfigForHero(hero))
                        navController.navigate(Routes.DRAW)
                    },
                    onColorHero = { hero ->
                        viewModel.prepareDraw(launchConfigForHero(hero, DrawingVersion.COLORING_BW))
                        navController.navigate(Routes.DRAW)
                    },
                    onUploadNewHero = { name, uri -> viewModel.uploadNewHero(name, uri) },
                    onOpenCreateHero = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.CREATE_HERO)
                    },
                    onOpenQuiz = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.QUIZ)
                    },
                    onOpenVideoLessons = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.VIDEO_LESSONS)
                    },
                    onOpenSecretHero = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.SECRET_HERO)
                    }
                )
            }

            composable(Routes.HERO_DETAIL) {
                val hero = uiState.libraryHeroes.firstOrNull { it.id == selectedHeroDetailId }
                    ?: uiState.libraryHeroes.first()
                HeroDetailScreen(
                    hero = hero,
                    heroArtworks = uiState.artworks.filter { it.heroId == hero.id },
                    onDrawHero = { targetHero ->
                        viewModel.prepareDraw(launchDrawConfigForHero(targetHero))
                        navController.navigate(Routes.DRAW)
                    },
                    onColorWithVersion = { targetHero, version ->
                        viewModel.prepareDraw(launchConfigForHero(targetHero, version))
                        navController.navigate(Routes.DRAW)
                    },
                    onOpen3DStudio = { targetHero ->
                        viewModel.prepare3DStudio(targetHero.linkedHeroId ?: HeroId.BLUE_MASTER, customize = false)
                        navController.navigate(Routes.STUDIO_3D)
                    },
                    onOpenQuiz = {
                        viewModel.soundEngine.playClick()
                        navController.navigate(Routes.QUIZ)
                    },
                    onSaveOverride = { viewModel.saveHeroOverride(it) },
                    onReplacePhoto = { id, uri -> viewModel.replaceHeroPhoto(id, uri) },
                    onDeleteCustomHero = { id ->
                        viewModel.deleteCustomHero(id)
                        navController.popBackStack()
                    },
                    onOpenArtwork = { art ->
                        viewModel.prepareDraw(
                            DrawLaunchConfig(
                                heroId = HeroId.fromKey(art.heroId),
                                worldId = art.worldId,
                                template = TemplateKind.entries.firstOrNull { it.name == art.templateKind } ?: TemplateKind.FULL_BODY,
                                isMagicMode = art.isMagicArt,
                                editingArtworkId = art.id,
                                editingArtworkPath = art.imagePath,
                                editingArtworkTitle = art.title,
                                overrideHeroKey = art.heroId,
                                overrideTitle = art.title,
                                overrideForceOutline = false
                            )
                        )
                        navController.navigate(Routes.DRAW)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.QUIZ) {
                QuizScreen(
                    heroes = uiState.libraryHeroes,
                    onQuizFinished = { difficulty, score, total ->
                        viewModel.recordQuizResult(difficulty, score, total)
                    },
                    onPlayGoodSound = { viewModel.soundEngine.playQuizCorrect() },
                    onPlayWrongSound = { viewModel.soundEngine.playQuizWrong() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CREATE_HERO) {
                CreateHeroScreen(
                    onSaveHero = { customHero ->
                        viewModel.saveCustomHero(customHero)
                        navController.popBackStack()
                    },
                    onDrawBlankHero = {
                        viewModel.prepareDraw(
                            DrawLaunchConfig(
                                heroId = HeroId.BLUE_MASTER,
                                worldId = "blue_galaxy",
                                template = TemplateKind.FULL_BODY,
                                overrideTitle = "My Custom Hero",
                                overrideHeroKey = "custom_blank",
                                overrideForceOutline = false
                            )
                        )
                        navController.navigate(Routes.DRAW)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.STUDIO_3D) {
                CharacterStudioScreen(
                    initialHeroId = studioHeroId,
                    startInCustomize = studioStartCustomize,
                    customizations = uiState.customizations,
                    onSaveCustomization = { viewModel.saveCustomization(it) },
                    onRestoreOriginal = { viewModel.restoreOriginalHero(it) },
                    onDrawHero = { heroId ->
                        viewModel.prepareDraw(
                            DrawLaunchConfig(
                                heroId = heroId,
                                worldId = JnspCatalog.hero(heroId).signatureWorldId
                            )
                        )
                        navController.navigate(Routes.DRAW)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DRAW) {
                DrawingStudioScreen(
                    initialHeroId = drawLaunch.heroId,
                    initialWorldId = drawLaunch.worldId,
                    initialTemplate = drawLaunch.template,
                    initialBackground = uiState.settings.defaultBackground,
                    isMagicMode = drawLaunch.isMagicMode,
                    activeMissionId = drawLaunch.missionId,
                    editingArtworkId = drawLaunch.editingArtworkId,
                    editingArtworkPath = drawLaunch.editingArtworkPath,
                    editingArtworkTitle = drawLaunch.editingArtworkTitle,
                    overrideTitle = drawLaunch.overrideTitle,
                    overrideHeroKey = drawLaunch.overrideHeroKey,
                    overrideSourceDrawableRes = drawLaunch.overrideSourceDrawableRes,
                    overrideSourceFilePath = drawLaunch.overrideSourceFilePath,
                    overrideVersion = drawLaunch.overrideVersion,
                    overrideForceOutline = drawLaunch.overrideForceOutline,
                    overrideIsPreMadeOutline = drawLaunch.overrideIsPreMadeOutline,
                    referenceSketchRes = drawLaunch.referenceSketchRes,
                    startInDrawReferenceMode = drawLaunch.startInDrawReferenceMode,
                    initialDrawingSubject = drawLaunch.initialDrawingSubject,
                    drawingSensitivity = uiState.settings.drawingSensitivity,
                    onSaveArtwork = { existingId, title, heroKey, worldId, template, bg, isMagic, col, bmp ->
                        viewModel.saveArtwork(existingId, title, heroKey, worldId, template, bg, isMagic, col, bmp)
                    },
                    onExportPng = { title, bmp -> viewModel.exportBitmapPng(title, bmp) },
                    onSharePng = { title, bmp -> viewModel.shareBitmapPng(title, bmp) },
                    onCompleteMission = { mid -> viewModel.completeMission(mid) },
                    onPlayStrokeSound = { viewModel.soundEngine.playBrushTick() },
                    onPlayFillSound = { viewModel.soundEngine.playColorFill() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.WORLDS) {
                WorldsScreen(
                    onOpenWorldDetail = { world ->
                        viewModel.selectWorldDetail(world.id)
                        navController.navigate(Routes.WORLD_DETAIL)
                    },
                    onOpenSolarPoster = { poster ->
                        val hasPreMadeBw = poster.coloringRes != null
                        viewModel.prepareDraw(
                            DrawLaunchConfig(
                                heroId = HeroId.BLUE_MASTER,
                                worldId = "space_station",
                                overrideTitle = poster.title,
                                overrideHeroKey = poster.id,
                                overrideSourceDrawableRes = poster.coloringRes ?: poster.imageRes,
                                overrideVersion = DrawingVersion.COLORING_BW,
                                overrideForceOutline = true,
                                overrideIsPreMadeOutline = hasPreMadeBw
                            )
                        )
                        navController.navigate(Routes.DRAW)
                    }
                )
            }

            composable(Routes.WORLD_DETAIL) {
                val world = ExtendedCatalog.mysteriousWorlds.firstOrNull { it.id == selectedWorldDetailId }
                    ?: ExtendedCatalog.mysteriousWorlds.first()
                WorldDetailScreen(
                    world = world,
                    onDrawLandscape = { targetWorld, useColoringTemplate ->
                        val hasPreMade = useColoringTemplate && targetWorld.coloringTemplateRes != null
                        val srcRes = if (hasPreMade) targetWorld.coloringTemplateRes else targetWorld.sceneryRes
                        viewModel.prepareDraw(
                            DrawLaunchConfig(
                                heroId = HeroId.BLUE_MASTER,
                                worldId = targetWorld.id,
                                overrideTitle = targetWorld.name,
                                overrideHeroKey = "world_${targetWorld.id}",
                                overrideSourceDrawableRes = srcRes,
                                overrideVersion = if (useColoringTemplate) DrawingVersion.COLORING_BW else DrawingVersion.ORIGINAL,
                                overrideForceOutline = srcRes != null,
                                overrideIsPreMadeOutline = hasPreMade
                            )
                        )
                        navController.navigate(Routes.DRAW)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.MISSIONS) {
                MissionsScreen(
                    completedMissionIds = uiState.completedMissionIds,
                    dailyCompletedIds = uiState.dailyCompletedIds,
                    totalStars = uiState.totalStars,
                    onStartMission = { mission ->
                        viewModel.prepareDraw(
                            DrawLaunchConfig(
                                heroId = mission.heroId,
                                worldId = mission.worldId,
                                template = mission.templateKind,
                                isMagicMode = mission.isMagicMode,
                                missionId = mission.id
                            )
                        )
                        navController.navigate(Routes.DRAW)
                    },
                    onStartDailyChallenge = { action ->
                        when (action) {
                            com.example.data.model.DailyChallengeAction.DRAW -> {
                                viewModel.prepareDraw(DrawLaunchConfig())
                                navController.navigate(Routes.DRAW)
                            }
                            com.example.data.model.DailyChallengeAction.COLOR -> {
                                val blue = uiState.libraryHeroes.firstOrNull { it.id == "blue_master" }
                                viewModel.prepareDraw(
                                    if (blue != null) launchConfigForHero(blue, DrawingVersion.COLORING_BW)
                                    else DrawLaunchConfig(overrideForceOutline = true, overrideVersion = DrawingVersion.COLORING_BW)
                                )
                                navController.navigate(Routes.DRAW)
                            }
                            com.example.data.model.DailyChallengeAction.ARENA -> navController.navigate(Routes.SUPERPOWER_ARENA)
                            com.example.data.model.DailyChallengeAction.QUIZ -> navController.navigate(Routes.QUIZ)
                            com.example.data.model.DailyChallengeAction.FUSION -> navController.navigate(Routes.FUSION_LAB)
                            com.example.data.model.DailyChallengeAction.LESSON -> navController.navigate(Routes.VIDEO_LESSONS)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.GALLERY) {
                GalleryScreen(
                    artworks = uiState.artworks,
                    unlockedAchievementIds = uiState.unlockedAchievementIds,
                    savedFusions = uiState.savedFusions,
                    onDeleteFusion = { viewModel.deleteFusion(it) },
                    onOpenFusionLab = { navController.navigate(Routes.FUSION_LAB) },
                    onStartDrawing = {
                        viewModel.prepareDraw(DrawLaunchConfig())
                        navController.navigate(Routes.DRAW)
                    },
                    onEditArtwork = { art ->
                        viewModel.prepareDraw(
                            DrawLaunchConfig(
                                heroId = HeroId.fromKey(art.heroId),
                                worldId = art.worldId,
                                template = TemplateKind.entries.firstOrNull { it.name == art.templateKind } ?: TemplateKind.FULL_BODY,
                                isMagicMode = art.isMagicArt,
                                editingArtworkId = art.id,
                                editingArtworkPath = art.imagePath,
                                editingArtworkTitle = art.title,
                                overrideHeroKey = art.heroId,
                                overrideTitle = art.title,
                                overrideForceOutline = false
                            )
                        )
                        navController.navigate(Routes.DRAW)
                    },
                    onRenameArtwork = { id, title, col -> viewModel.renameArtwork(id, title, col) },
                    onDeleteArtwork = { viewModel.deleteArtwork(it) },
                    onExportArtwork = { viewModel.exportSavedArtwork(it) },
                    onShareArtwork = { viewModel.shareSavedArtwork(it) }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settings = uiState.settings,
                    totalStars = uiState.totalStars,
                    savedArtCount = uiState.artworks.size,
                    unlockedBadges = uiState.unlockedAchievementIds.size,
                    onToggleSfx = { viewModel.toggleSfx(it) },
                    onToggleMusic = { viewModel.toggleMusic(it) },
                    onMusicVolumeChange = { viewModel.setMusicVolume(it) },
                    onSfxVolumeChange = { viewModel.setSfxVolume(it) },
                    onTestSfx = { viewModel.soundEngine.playSelectHero() },
                    onToggleAnimations = { viewModel.toggleAnimations(it) },
                    onToggleReducedMotion = { viewModel.toggleReducedMotion(it) },
                    onLanguageChange = { viewModel.setLanguage(it) },
                    onDrawingSensitivityChange = { viewModel.setDrawingSensitivity(it) },
                    onClearUniverseData = { viewModel.clearUniverseProgressOnly() },
                    onOpenOwnerAdmin = { navController.navigate(Routes.OWNER_ADMIN) },
                    onDefaultBgChange = { viewModel.setDefaultBackground(it) },
                    onReplayTutorial = { viewModel.openTutorial() },
                    onReplayIntro = { viewModel.replayIntro() },
                    onOpenChannel = { navController.navigate(Routes.CHANNEL) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SECRET_HERO) {
                SecretHeroScreen(
                    settings = uiState.settings,
                    onSubmitSecretCode = { code, cb -> viewModel.submitSecretCode(code, cb) },
                    onDrawHero = { hero ->
                        viewModel.prepareDraw(launchDrawConfigForHero(hero))
                        navController.navigate(Routes.DRAW)
                    },
                    onColorHero = { hero ->
                        viewModel.prepareDraw(launchConfigForHero(hero, DrawingVersion.COLORING_BW))
                        navController.navigate(Routes.DRAW)
                    },
                    onOwnerSaveCode = { viewModel.ownerSaveSecretCode(it) },
                    onOwnerSaveYoutubeUrl = { viewModel.ownerSaveYoutubeUrl(it) },
                    onOwnerResetWeeklyAttempt = { viewModel.ownerResetWeeklyAttempt() },
                    onOwnerResetUnlock = { viewModel.ownerResetSecretUnlock() },
                    onPlaySuccessSound = { viewModel.soundEngine.playQuizCorrect() },
                    onPlayWrongSound = { viewModel.soundEngine.playQuizWrong() },
                    onPlayQuizComplete = { viewModel.soundEngine.playQuizComplete() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.VIDEO_LESSONS) {
                VideoLessonsScreen(
                    heroes = uiState.libraryHeroes,
                    customLessons = uiState.customLessons,
                    onLessonPracticed = { viewModel.recordLessonPracticed() },
                    onDrawHero = { hero ->
                        viewModel.prepareDraw(launchDrawConfigForHero(hero))
                        navController.navigate(Routes.DRAW)
                    },
                    onColorHero = { hero ->
                        viewModel.prepareDraw(launchConfigForHero(hero, DrawingVersion.COLORING_BW))
                        navController.navigate(Routes.DRAW)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SUPERPOWER_ARENA) {
                com.example.ui.screens.SuperpowerArenaScreen(
                    heroes = uiState.libraryHeroes,
                    animationsEnabled = uiState.settings.animationsEnabled,
                    reducedMotion = uiState.settings.reducedMotion,
                    arenaTestsCount = uiState.settings.arenaTestsCount,
                    onPowerTested = { viewModel.recordArenaTest() },
                    onPlayPowerSound = { viewModel.soundEngine.playPowerEffect() },
                    onPlayHitSound = { viewModel.soundEngine.playArenaHit() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FUSION_LAB) {
                com.example.ui.screens.FusionLabScreen(
                    heroes = uiState.libraryHeroes,
                    savedFusions = uiState.savedFusions,
                    animationsEnabled = uiState.settings.animationsEnabled,
                    reducedMotion = uiState.settings.reducedMotion,
                    onSaveFusion = { viewModel.saveFusion(it) },
                    onDeleteFusion = { viewModel.deleteFusion(it) },
                    onPlayFusionSound = { viewModel.soundEngine.playFusionActivate() },
                    onPlayTestSound = { viewModel.soundEngine.playPowerEffect() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.MINI_GAMES) {
                com.example.ui.screens.MiniGamesScreen(
                    heroes = uiState.libraryHeroes,
                    animationsEnabled = uiState.settings.animationsEnabled,
                    reducedMotion = uiState.settings.reducedMotion,
                    miniGamesPlayedCount = uiState.settings.miniGamesPlayedCount,
                    onGameFinished = { viewModel.recordMiniGamePlayed() },
                    onOpenQuiz = { navController.navigate(Routes.QUIZ) },
                    onOpenDrawHero = { hero ->
                        viewModel.prepareDraw(launchDrawConfigForHero(hero))
                        navController.navigate(Routes.DRAW)
                    },
                    onOpenColorHero = { hero ->
                        viewModel.prepareDraw(launchConfigForHero(hero, DrawingVersion.COLORING_BW))
                        navController.navigate(Routes.DRAW)
                    },
                    onOpenDrawSubject = { subject ->
                        viewModel.prepareDraw(DrawLaunchConfig(overrideForceOutline = true, initialDrawingSubject = subject))
                        navController.navigate(Routes.DRAW)
                    },
                    onPlayGoodSound = { viewModel.soundEngine.playQuizCorrect() },
                    onPlayWrongSound = { viewModel.soundEngine.playQuizWrong() },
                    onPlayCompleteSound = { viewModel.soundEngine.playQuizComplete() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ACHIEVEMENTS) {
                com.example.ui.screens.AchievementsScreen(
                    artworksCount = uiState.artworks.size,
                    arenaTestsCount = uiState.settings.arenaTestsCount,
                    fusionsCount = uiState.savedFusions.size,
                    quizCount = uiState.quizRecords.size,
                    miniGamesCount = uiState.settings.miniGamesPlayedCount,
                    dailyCompletedCount = uiState.dailyCompletedIds.size,
                    lessonsCompletedCount = uiState.settings.completedLessonsCount,
                    secretHeroUnlocked = uiState.settings.secretHeroUnlocked,
                    totalStars = uiState.totalStars,
                    animationsEnabled = uiState.settings.animationsEnabled,
                    reducedMotion = uiState.settings.reducedMotion,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.OWNER_ADMIN) {
                com.example.ui.screens.OwnerAdminScreen(
                    settings = uiState.settings,
                    customLessons = uiState.customLessons,
                    onUpdatePasscode = { viewModel.ownerUpdatePasscode(it) },
                    onSaveSecretCode = { viewModel.ownerSaveSecretCode(it) },
                    onSaveYoutubeUrl = { viewModel.ownerSaveYoutubeUrl(it) },
                    onResetWeeklyLock = { viewModel.ownerResetWeeklyAttempt() },
                    onResetSecretUnlock = { viewModel.ownerResetSecretUnlock() },
                    onAddCustomLesson = { viewModel.addCustomLesson(it) },
                    onDeleteCustomLesson = { viewModel.deleteCustomLesson(it) },
                    onOpenCreateHero = { navController.navigate(Routes.CREATE_HERO) },
                    onOpenHeroesManager = { navigateTopLevel(Routes.HEROES) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CHANNEL) {
                YoutubeChannelScreen(
                    channelUrl = uiState.settings.youtubeChannelUrl,
                    onVisitChannel = { url ->
                        runCatching {
                            val safeUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                        }
                    },
                    onUpdateChannelUrl = { viewModel.ownerSaveYoutubeUrl(it) },
                    onReplayIntro = { viewModel.replayIntro() },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }

    // First-time Welcome Tutorial Dialog
    if (showTutorial) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissTutorial() },
            containerColor = CosmicSurface,
            title = {
                Text(
                    "Welcome to JSMD!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MechaCyan,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Explore 14+ superheroes, upload photos, or create your own hero.", color = Color.White)
                    Text("2. Auto-generate B&W Coloring, Easy, Detailed, and Sketch templates.", color = Color.White)
                    Text("3. Paint with boundary-aware Fill Bucket, 7 color palettes & custom HSV picker.", color = Color.White)
                    Text("4. Test your knowledge in the Quiz and explore 20 Mysterious Worlds!", color = RadiantGold)
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissTutorial() },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("LET'S DRAW!", style = MaterialTheme.typography.labelLarge) }
            }
        )
    }

    // Mission Completed Reward Dialog
    missionReward?.let { mission ->
        AlertDialog(
            onDismissRequest = { missionReward = null },
            containerColor = CosmicSurface,
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(6.dp))
                    Text("MISSION COMPLETE!", style = MaterialTheme.typography.headlineMedium, color = NeonGreen)
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(mission.title, style = MaterialTheme.typography.titleMedium, color = Color.White, textAlign = TextAlign.Center)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RadiantGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, RadiantGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+${mission.starsReward} Stars  •  ${mission.badgeName}", color = RadiantGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { missionReward = null },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color(0xFF042614)),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("AWESOME!") }
            }
        )
    }
    } // end CompositionLocalProvider(LocalSoundEngine)
}
