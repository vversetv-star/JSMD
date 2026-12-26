package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DrawingSubject
import com.example.data.model.LibraryHero
import com.example.data.model.UniverseCatalog
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random

private enum class MiniGameKind(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentHex: Long
) {
    MEMORY("Memory Matching Game", "Flip & match 6 superhero pairs!", Icons.Filled.GridView, 0xFF38B6FF),
    COLOR_MATCH("Color Matching Challenge", "Pick each superhero's signature armor color.", Icons.Filled.Palette, 0xFFA259FF),
    SHAPE_PUZZLE("Shape Puzzle", "Match the chest core emblem shape to the hero.", Icons.Filled.Category, 0xFFFFC83D),
    PICTURE_COMPLETE("Picture Completion", "Part of the portrait is hidden — spot the hero!", Icons.Filled.Extension, 0xFF00E5FF),
    HERO_QUIZ("Superhero Quiz", "Full multi-difficulty JNSP trivia quiz.", Icons.Filled.Quiz, 0xFF22E58B),
    POWER_ID("Power Identification", "Which hero owns this special superpower?", Icons.Filled.Bolt, 0xFFFF4DA6),
    DRAW_CHALLENGE("Drawing Challenge", "Accept a random fun drawing prompt!", Icons.Filled.Brush, 0xFF1E90FF),
    COLOR_CHALLENGE("Coloring Challenge", "Color a random superhero outline page!", Icons.Filled.Palette, 0xFF9333EA),
    HERO_RECOGNITION("Hero Recognition", "Guess the hero from a dark silhouette clue!", Icons.Filled.Search, 0xFFFF9500),
    MINI_RACING("Mini Racing Game", "Dodge meteors & collect stars in a hover-racer!", Icons.Filled.DirectionsCar, 0xFFFF2A4B)
}

@Composable
fun MiniGamesScreen(
    heroes: List<LibraryHero>,
    animationsEnabled: Boolean,
    reducedMotion: Boolean,
    miniGamesPlayedCount: Int,
    onGameFinished: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenDrawHero: (LibraryHero) -> Unit,
    onOpenColorHero: (LibraryHero) -> Unit,
    onOpenDrawSubject: (DrawingSubject) -> Unit,
    onPlayGoodSound: () -> Unit,
    onPlayWrongSound: () -> Unit,
    onPlayCompleteSound: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeGame by remember { mutableStateOf<MiniGameKind?>(null) }
    val shouldAnimate = animationsEnabled && !reducedMotion

    BackHandler {
        if (activeGame != null) activeGame = null else onBack()
    }

    CosmicBackdrop(
        accentPrimary = RadiantGold,
        accentSecondary = ElectricBlue,
        animate = shouldAnimate,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (activeGame != null) activeGame = null else onBack() },
                    modifier = Modifier.testTag("minigames_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = Color.White)
                }
                Column {
                    Text(
                        activeGame?.title ?: "MINI GAMES ZONE",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        if (activeGame == null) "10 Fun Superhero Games • $miniGamesPlayedCount Played"
                        else activeGame!!.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MechaCyan
                    )
                }
            }

            when (activeGame) {
                null -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(MiniGameKind.entries.chunked(2)) { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { kind ->
                                    val accent = Color(kind.accentHex)
                                    GlowingCard(
                                        accentColor = accent,
                                        modifier = Modifier.weight(1f).testTag("minigame_${kind.name.lowercase()}"),
                                        onClick = {
                                            when (kind) {
                                                MiniGameKind.HERO_QUIZ -> {
                                                    onGameFinished()
                                                    onOpenQuiz()
                                                }
                                                else -> activeGame = kind
                                            }
                                        }
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth().height(112.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(accent.copy(alpha = 0.25f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(kind.icon, null, tint = accent, modifier = Modifier.size(22.dp))
                                            }
                                            Text(kind.title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 2)
                                            Text(kind.subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 2)
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                MiniGameKind.MEMORY -> MemoryMatchGame(
                    heroes = heroes,
                    onWin = {
                        onPlayCompleteSound()
                        onGameFinished()
                    },
                    onGood = onPlayGoodSound,
                    onWrong = onPlayWrongSound
                )

                MiniGameKind.COLOR_MATCH -> ColorMatchGame(
                    heroes = heroes,
                    onGood = onPlayGoodSound,
                    onWrong = onPlayWrongSound,
                    onComplete = {
                        onPlayCompleteSound()
                        onGameFinished()
                    }
                )

                MiniGameKind.SHAPE_PUZZLE -> ShapePuzzleGame(
                    heroes = heroes,
                    onGood = onPlayGoodSound,
                    onWrong = onPlayWrongSound,
                    onComplete = {
                        onPlayCompleteSound()
                        onGameFinished()
                    }
                )

                MiniGameKind.PICTURE_COMPLETE -> PictureCompletionGame(
                    heroes = heroes,
                    onGood = onPlayGoodSound,
                    onWrong = onPlayWrongSound,
                    onComplete = {
                        onPlayCompleteSound()
                        onGameFinished()
                    }
                )

                MiniGameKind.POWER_ID -> PowerIdGame(
                    heroes = heroes,
                    onGood = onPlayGoodSound,
                    onWrong = onPlayWrongSound,
                    onComplete = {
                        onPlayCompleteSound()
                        onGameFinished()
                    }
                )

                MiniGameKind.HERO_RECOGNITION -> HeroRecognitionGame(
                    heroes = heroes,
                    onGood = onPlayGoodSound,
                    onWrong = onPlayWrongSound,
                    onComplete = {
                        onPlayCompleteSound()
                        onGameFinished()
                    }
                )

                MiniGameKind.DRAW_CHALLENGE -> ChallengePromptCard(
                    title = "Creative Drawing Challenge",
                    description = "Spin for a random superhero or category drawing prompt, then open the Drawing Studio!",
                    heroes = heroes,
                    isColorMode = false,
                    onLaunchHero = {
                        onGameFinished()
                        onOpenDrawHero(it)
                    },
                    onLaunchSubject = {
                        onGameFinished()
                        onOpenDrawSubject(it)
                    }
                )

                MiniGameKind.COLOR_CHALLENGE -> ChallengePromptCard(
                    title = "Speed Coloring Challenge",
                    description = "Pick a random superhero outline page and paint it using your favorite color palette!",
                    heroes = heroes,
                    isColorMode = true,
                    onLaunchHero = {
                        onGameFinished()
                        onOpenColorHero(it)
                    },
                    onLaunchSubject = {
                        onGameFinished()
                        onOpenDrawSubject(it)
                    }
                )

                MiniGameKind.MINI_RACING -> CosmicHoverRaceGame(
                    shouldAnimate = shouldAnimate,
                    onStarCollected = onPlayGoodSound,
                    onCrash = {
                        onPlayWrongSound()
                        onGameFinished()
                    }
                )

                MiniGameKind.HERO_QUIZ -> Unit
            }
        }
    }
}

@Composable
private fun HeroThumbnail(hero: LibraryHero, modifier: Modifier = Modifier, silhouette: Boolean = false) {
    val cf = if (silhouette) ColorFilter.tint(Color.Black) else null
    when {
        !hero.customImagePath.isNullOrBlank() && File(hero.customImagePath).exists() ->
            AsyncImage(File(hero.customImagePath), hero.name, contentScale = ContentScale.Crop, colorFilter = cf, modifier = modifier)
        hero.portraitRes != null ->
            JsmdDrawableImage(hero.portraitRes, hero.name, modifier = modifier)
        hero.customSpec != null ->
            CustomHeroAvatar(hero.customSpec, modifier = modifier)
    }
}

// 1. MEMORY MATCHING GAME
@Composable
private fun MemoryMatchGame(
    heroes: List<LibraryHero>,
    onWin: () -> Unit,
    onGood: () -> Unit,
    onWrong: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var roundSeed by remember { mutableIntStateOf(0) }
    val deck = remember(heroes, roundSeed) {
        val chosen = heroes.shuffled().take(6)
        (chosen + chosen).shuffled()
    }
    val flippedIndices = remember(roundSeed) { mutableStateListOf<Int>() }
    val matchedIds = remember(roundSeed) { mutableStateListOf<String>() }
    var moves by remember(roundSeed) { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Matches: ${matchedIds.size}/6  •  Moves: $moves", style = MaterialTheme.typography.titleMedium, color = RadiantGold)
            Button(onClick = { roundSeed++ }, shape = RoundedCornerShape(12.dp), modifier = Modifier.height(48.dp)) {
                Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("RESTART")
            }
        }
        deck.chunked(3).forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
                row.forEachIndexed { c, hero ->
                    val idx = r * 3 + c
                    val isMatched = hero.id in matchedIds
                    val isFaceUp = isMatched || idx in flippedIndices
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isFaceUp) CosmicSurfaceElevated else ElectricBlue.copy(alpha = 0.25f),
                        border = BorderStroke(1.5.dp, if (isMatched) NeonGreen else if (isFaceUp) hero.primaryColor else CosmicBorder),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(enabled = !busy && !isFaceUp) {
                                flippedIndices.add(idx)
                                if (flippedIndices.size == 2) {
                                    moves++
                                    val a = flippedIndices[0]
                                    val b = flippedIndices[1]
                                    if (deck[a].id == deck[b].id) {
                                        onGood()
                                        matchedIds.add(deck[a].id)
                                        flippedIndices.clear()
                                        if (matchedIds.size == 6) onWin()
                                    } else {
                                        onWrong()
                                        busy = true
                                        scope.launch {
                                            delay(650L)
                                            flippedIndices.clear()
                                            busy = false
                                        }
                                    }
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(6.dp)) {
                            if (isFaceUp) {
                                HeroThumbnail(hero, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)))
                            } else {
                                Icon(Icons.Filled.Star, contentDescription = "Hidden card", tint = MechaCyan, modifier = Modifier.size(34.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// 2. COLOR MATCHING CHALLENGE
@Composable
private fun ColorMatchGame(heroes: List<LibraryHero>, onGood: () -> Unit, onWrong: () -> Unit, onComplete: () -> Unit) {
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val rounds = remember(heroes) { heroes.shuffled().take(5) }
    val finished = qIndex >= rounds.size

    if (finished) {
        MiniGameResultCard(score, rounds.size) { qIndex = 0; score = 0 }
        return
    }
    val target = rounds[qIndex]
    val options = remember(qIndex, rounds) {
        (listOf(target) + heroes.filter { it.id != target.id }.shuffled().take(3)).shuffled()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Round ${qIndex + 1}/${rounds.size}  •  Score $score", color = RadiantGold, style = MaterialTheme.typography.titleMedium)
        Text("Which color matches ${target.name}?", color = Color.White, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text("Hint: ${target.mainColorsText}", color = MechaCyan, style = MaterialTheme.typography.bodySmall)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            options.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    pair.forEach { opt ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = opt.primaryColor,
                            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(100.dp)
                                .clickable {
                                    if (opt.id == target.id) { score++; onGood() } else onWrong()
                                    if (qIndex + 1 >= rounds.size) onComplete()
                                    qIndex++
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(opt.mainColorsText.substringBefore(","), color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. SHAPE PUZZLE
@Composable
private fun ShapePuzzleGame(heroes: List<LibraryHero>, onGood: () -> Unit, onWrong: () -> Unit, onComplete: () -> Unit) {
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val rounds = remember(heroes) { heroes.shuffled().take(5) }
    if (qIndex >= rounds.size) {
        MiniGameResultCard(score, rounds.size) { qIndex = 0; score = 0 }
        return
    }
    val target = rounds[qIndex]
    val choices = remember(qIndex, rounds) {
        (listOf(target.chestSymbol) + heroes.filter { it.id != target.id }.map { it.chestSymbol }.distinct().shuffled().take(3)).shuffled()
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Puzzle ${qIndex + 1}/${rounds.size}  •  Score $score", color = RadiantGold, style = MaterialTheme.typography.titleMedium)
        HeroThumbnail(target, modifier = Modifier.size(150.dp).clip(RoundedCornerShape(22.dp)))
        Text("Which emblem shape belongs to ${target.name}?", color = Color.White, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        choices.forEach { emblem ->
            Button(
                onClick = {
                    if (emblem == target.chestSymbol) { score++; onGood() } else onWrong()
                    if (qIndex + 1 >= rounds.size) onComplete()
                    qIndex++
                },
                colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceElevated, contentColor = Color.White),
                border = BorderStroke(1.dp, target.primaryColor.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text(emblem, maxLines = 1)
            }
        }
    }
}

// 4. PICTURE COMPLETION GAME
@Composable
private fun PictureCompletionGame(heroes: List<LibraryHero>, onGood: () -> Unit, onWrong: () -> Unit, onComplete: () -> Unit) {
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val rounds = remember(heroes) { heroes.shuffled().take(5) }
    if (qIndex >= rounds.size) {
        MiniGameResultCard(score, rounds.size) { qIndex = 0; score = 0 }
        return
    }
    val target = rounds[qIndex]
    val options = remember(qIndex, rounds) {
        (listOf(target) + heroes.filter { it.id != target.id }.shuffled().take(3)).shuffled()
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Round ${qIndex + 1}/${rounds.size}  •  Score $score", color = RadiantGold, style = MaterialTheme.typography.titleMedium)
        Box(modifier = Modifier.size(190.dp).clip(RoundedCornerShape(22.dp)).background(CosmicSurface)) {
            HeroThumbnail(target, modifier = Modifier.fillMaxSize())
            // Hide 3 quadrants playfully!
            Box(Modifier.fillMaxWidth(0.5f).height(95.dp).align(Alignment.TopEnd).background(Color(0xFF0A1024)))
            Box(Modifier.fillMaxWidth(0.5f).height(95.dp).align(Alignment.BottomStart).background(Color(0xFF0A1024)))
            Box(Modifier.fillMaxWidth(0.5f).height(95.dp).align(Alignment.BottomEnd).background(Color(0xFF0A1024)))
            Text("?", style = MaterialTheme.typography.displayMedium, color = MechaCyan, modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp))
        }
        Text("Spot the missing hero!", color = Color.White, style = MaterialTheme.typography.titleMedium)
        options.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { opt ->
                    Button(
                        onClick = {
                            if (opt.id == target.id) { score++; onGood() } else onWrong()
                            if (qIndex + 1 >= rounds.size) onComplete()
                            qIndex++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceElevated, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) { Text(opt.name, maxLines = 1) }
                }
            }
        }
    }
}

// 6. POWER IDENTIFICATION GAME
@Composable
private fun PowerIdGame(heroes: List<LibraryHero>, onGood: () -> Unit, onWrong: () -> Unit, onComplete: () -> Unit) {
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val rounds = remember(heroes) {
        heroes.shuffled().take(5).map { h -> h to UniverseCatalog.powersForHero(h).first() }
    }
    if (qIndex >= rounds.size) {
        MiniGameResultCard(score, rounds.size) { qIndex = 0; score = 0 }
        return
    }
    val (target, power) = rounds[qIndex]
    val options = remember(qIndex, rounds) {
        (listOf(target) + heroes.filter { it.id != target.id }.shuffled().take(3)).shuffled()
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Round ${qIndex + 1}/${rounds.size}  •  Score $score", color = RadiantGold, style = MaterialTheme.typography.titleMedium)
        GlowingCard(accentColor = NeonPink) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Bolt, null, tint = RadiantGold, modifier = Modifier.size(40.dp))
                Text(power.name, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(power.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, textAlign = TextAlign.Center)
            }
        }
        Text("Which superhero owns this power?", color = Color.White, style = MaterialTheme.typography.titleMedium)
        options.forEach { opt ->
            Button(
                onClick = {
                    if (opt.id == target.id) { score++; onGood() } else onWrong()
                    if (qIndex + 1 >= rounds.size) onComplete()
                    qIndex++
                },
                colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceElevated, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(opt.name) }
        }
    }
}

// 9. HERO RECOGNITION GAME (Dark Mystery Silhouette Clue)
@Composable
private fun HeroRecognitionGame(heroes: List<LibraryHero>, onGood: () -> Unit, onWrong: () -> Unit, onComplete: () -> Unit) {
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var revealHint by remember { mutableStateOf(false) }
    val rounds = remember(heroes) { heroes.shuffled().take(5) }
    if (qIndex >= rounds.size) {
        MiniGameResultCard(score, rounds.size) { qIndex = 0; score = 0; revealHint = false }
        return
    }
    val target = rounds[qIndex]
    val options = remember(qIndex, rounds) {
        (listOf(target) + heroes.filter { it.id != target.id }.shuffled().take(3)).shuffled()
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Mystery ${qIndex + 1}/${rounds.size}  •  Score $score", color = RadiantGold, style = MaterialTheme.typography.titleMedium)
        Box(modifier = Modifier.size(180.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFF060A18)), contentAlignment = Alignment.Center) {
            HeroThumbnail(target, modifier = Modifier.fillMaxSize().alpha(if (revealHint) 0.9f else 0.14f))
            if (!revealHint) Icon(Icons.Filled.Visibility, null, tint = MechaCyan, modifier = Modifier.size(48.dp))
        }
        Text("World: ${target.homeWorld} • Eyes: ${target.eyeColorText}", color = MechaCyan, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        Button(onClick = { revealHint = true }, colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple), modifier = Modifier.height(48.dp)) {
            Text("SHOW PEEK HINT")
        }
        options.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { opt ->
                    Button(
                        onClick = {
                            if (opt.id == target.id) { score++; onGood() } else onWrong()
                            revealHint = false
                            if (qIndex + 1 >= rounds.size) onComplete()
                            qIndex++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceElevated, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) { Text(opt.name, maxLines = 1) }
                }
            }
        }
    }
}

// 7 & 8. DRAWING / COLORING CHALLENGE LAUNCHER
@Composable
private fun ChallengePromptCard(
    title: String,
    description: String,
    heroes: List<LibraryHero>,
    isColorMode: Boolean,
    onLaunchHero: (LibraryHero) -> Unit,
    onLaunchSubject: (DrawingSubject) -> Unit
) {
    var spinCount by remember { mutableIntStateOf(0) }
    val heroPick = remember(spinCount, heroes) { heroes.random() }
    val subjectPick = remember(spinCount) { UniverseCatalog.drawingSubjects.random() }
    val pickSubject = !isColorMode && spinCount % 2 == 1

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        GlowingCard(accentColor = if (isColorMode) ShadowPurple else ElectricBlue) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text(title, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (pickSubject) "Prompt: Draw a ${subjectPick.name} (${subjectPick.category.label})!"
                    else "Prompt: ${if (isColorMode) "Color" else "Draw"} ${heroPick.name}!",
                    style = MaterialTheme.typography.titleLarge,
                    color = RadiantGold,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                if (!pickSubject) {
                    HeroThumbnail(heroPick, modifier = Modifier.size(140.dp).clip(RoundedCornerShape(18.dp)))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { spinCount++ }, colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceElevated), modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("NEW PROMPT")
                    }
                    Button(
                        onClick = {
                            if (pickSubject) onLaunchSubject(subjectPick) else onLaunchHero(heroPick)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isColorMode) ShadowPurple else ElectricBlue),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("START!")
                    }
                }
            }
        }
    }
}

// 10. MINI RACING GAME (Original Fictional Cosmic Hover-Racer)
@Composable
private fun CosmicHoverRaceGame(
    shouldAnimate: Boolean,
    onStarCollected: () -> Unit,
    onCrash: () -> Unit
) {
    var lane by remember { mutableIntStateOf(1) } // 0, 1, 2
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var obstacleLane by remember { mutableIntStateOf(Random.nextInt(3)) }
    var obstacleY by remember { mutableStateOf(0f) }
    var starLane by remember { mutableIntStateOf((obstacleLane + 1) % 3) }
    var starY by remember { mutableStateOf(-0.45f) }

    LaunchedEffect(running, shouldAnimate) {
        while (running) {
            val step = if (shouldAnimate) 0.032f else 0.025f
            delay(36L)
            obstacleY += step
            starY += step
            if (obstacleY in 0.78f..0.91f && obstacleLane == lane) {
                running = false
                bestScore = maxOf(bestScore, score)
                onCrash()
            } else if (obstacleY > 1.05f) {
                obstacleY = -0.1f
                obstacleLane = Random.nextInt(3)
                score += 10
            }
            if (starY in 0.78f..0.92f && starLane == lane) {
                score += 25
                onStarCollected()
                starY = -0.4f
                starLane = Random.nextInt(3)
            } else if (starY > 1.05f) {
                starY = -0.35f
                starLane = (obstacleLane + 1 + Random.nextInt(2)) % 3
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("SCORE: $score", style = MaterialTheme.typography.titleMedium, color = MechaCyan, fontWeight = FontWeight.Bold)
            Text("BEST: $bestScore", style = MaterialTheme.typography.titleMedium, color = RadiantGold, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF060B1A))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val laneW = size.width / 3f
                // Lane dividers
                drawLine(ElectricBlue.copy(alpha = 0.4f), Offset(laneW, 0f), Offset(laneW, size.height), 4f)
                drawLine(ElectricBlue.copy(alpha = 0.4f), Offset(laneW * 2f, 0f), Offset(laneW * 2f, size.height), 4f)
                // Obstacle meteor
                val obsCenter = Offset(laneW * obstacleLane + laneW / 2f, size.height * obstacleY)
                drawCircle(Color(0xFFFF2A4B), 24.dp.toPx(), obsCenter)
                drawCircle(Color(0xFFFF8A5B), 12.dp.toPx(), obsCenter)
                // Bonus star
                val starCenter = Offset(laneW * starLane + laneW / 2f, size.height * starY)
                drawCircle(RadiantGold, 16.dp.toPx(), starCenter)
                // Player original fictional hover-racer
                val px = laneW * lane + laneW / 2f
                val py = size.height * 0.85f
                drawRoundRect(
                    color = MechaCyan,
                    topLeft = Offset(px - 22.dp.toPx(), py - 30.dp.toPx()),
                    size = Size(44.dp.toPx(), 60.dp.toPx()),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )
                drawCircle(Color.White, 10.dp.toPx(), Offset(px, py - 8.dp.toPx()))
            }
            if (!running) {
                Surface(color = Color.Black.copy(alpha = 0.78f), modifier = Modifier.fillMaxSize()) {
                    Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("RACE OVER!", style = MaterialTheme.typography.headlineMedium, color = RadiantGold, fontWeight = FontWeight.ExtraBold)
                        Text("Final Score: $score", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                score = 0; lane = 1; obstacleY = 0f; starY = -0.45f; running = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color(0xFF042614)),
                            modifier = Modifier.height(48.dp)
                        ) { Text("RACE AGAIN!") }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { lane = (lane - 1).coerceAtLeast(0) }, modifier = Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(14.dp)) {
                Text("◀ LEFT", style = MaterialTheme.typography.titleMedium)
            }
            Button(onClick = { lane = (lane + 1).coerceAtMost(2) }, modifier = Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(14.dp)) {
                Text("RIGHT ▶", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun MiniGameResultCard(score: Int, total: Int, onRestart: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        GlowingCard(accentColor = NeonGreen) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Star, null, tint = RadiantGold, modifier = Modifier.size(64.dp))
                Text("CHALLENGE COMPLETE!", style = MaterialTheme.typography.headlineSmall, color = NeonGreen, fontWeight = FontWeight.ExtraBold)
                Text("You scored $score / $total!", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Button(onClick = onRestart, shape = RoundedCornerShape(14.dp), modifier = Modifier.height(48.dp)) {
                    Text("PLAY AGAIN")
                }
            }
        }
    }
}
