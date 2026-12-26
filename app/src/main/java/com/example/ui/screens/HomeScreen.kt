package com.example.ui.screens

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.HeroId
import com.example.data.model.LibraryHero
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.HeroActionButton
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StarCounterPill
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary
import java.io.File
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HomeScreen(
    heroes: List<LibraryHero>,
    totalStars: Int,
    savedArtCount: Int,
    completedMissions: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean = true,
    secretHeroUnlocked: Boolean = false,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit = {},
    onOpenTutorial: () -> Unit,
    onStartDrawing: () -> Unit,
    onOpenColoringStudio: () -> Unit,
    onOpenHeroes: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenCreateHero: () -> Unit,
    onOpen3DStudio: (HeroId) -> Unit,
    onOpenWorlds: () -> Unit,
    onOpenMagicArt: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenSecretHero: () -> Unit = {},
    onOpenVideoLessons: () -> Unit = {},
    onOpenChannel: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenHeroDetail: (LibraryHero) -> Unit,
    modifier: Modifier = Modifier
) {
    val floatTransition = rememberInfiniteTransition(label = "hero_idle")
    val phase by floatTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "float_phase"
    )

    CosmicBackdrop(
        accentPrimary = ElectricBlue,
        accentSecondary = ShadowPurple,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        JsmdDrawableImage(
                            resId = R.drawable.img_jsmd_icon,
                            contentDescription = stringResource(R.string.app_short_name),
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Column {
                            Text("JSMD", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            Text("JNSP GAMES & ADVENTURES", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        StarCounterPill(stars = totalStars, onClick = onOpenMissions)
                        IconButton(onClick = onToggleMusic, modifier = Modifier.testTag("home_music_button")) {
                            Icon(if (musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff, "Toggle background music", tint = if (musicEnabled) RadiantGold else TextSecondary)
                        }
                        IconButton(onClick = onToggleSound, modifier = Modifier.testTag("home_sound_button")) {
                            Icon(if (soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff, stringResource(R.string.cd_sound_toggle), tint = if (soundEnabled) MechaCyan else TextSecondary)
                        }
                        IconButton(onClick = onOpenTutorial, modifier = Modifier.testTag("home_tutorial_button")) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, "How to play guide", tint = TextSecondary)
                        }
                    }
                }
            }

            // Epic Banner
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CosmicSurface,
                    border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(MechaCyan, ElectricBlue, CrimsonRed, ShadowPurple))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9.5f)) {
                        JsmdDrawableImage(R.drawable.img_jnsp_banner, "JNSP Superhero Universe", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xFF050814).copy(alpha = 0.25f), Color(0xFF050814).copy(alpha = 0.94f)),
                                    startY = size.height * 0.28f,
                                    endY = size.height
                                )
                            )
                        }
                        Column(
                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("JNSP MYSTERIOUS DRAWING", style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(2.dp))
                            Text("DRAW • COLOR • LEARN • QUIZ • EXPLORE!", style = MaterialTheme.typography.labelLarge, color = RadiantGold, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            // Featured Hero Squad Row (shows original 4 + newly uploaded heroes!)
            item {
                SectionHeader(
                    title = "SUPERHERO LIBRARY (${heroes.size})",
                    subtitle = "Tap any hero for profile, 5 drawing templates & coloring",
                    accentColor = MechaCyan
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(heroes.take(10), key = { _, h -> h.id }) { idx, hero ->
                        val offsetY = (sin(phase + idx * 1.1f) * 4f).roundToInt()
                        Surface(
                            modifier = Modifier
                                .offset { IntOffset(0, offsetY) }
                                .width(110.dp)
                                .testTag("home_hero_${hero.id}")
                                .clickable { onOpenHeroDetail(hero) },
                            shape = RoundedCornerShape(18.dp),
                            color = CosmicSurface,
                            border = BorderStroke(1.4.dp, hero.primaryColor.copy(alpha = 0.85f))
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                                Box(modifier = Modifier.size(88.dp).clip(RoundedCornerShape(14.dp))) {
                                    when {
                                        !hero.customImagePath.isNullOrBlank() && File(hero.customImagePath).exists() ->
                                            AsyncImage(File(hero.customImagePath), hero.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                        hero.portraitRes != null ->
                                            JsmdDrawableImage(hero.portraitRes, hero.name, modifier = Modifier.fillMaxSize())
                                        hero.customSpec != null ->
                                            CustomHeroAvatar(hero.customSpec, modifier = Modifier.fillMaxSize())
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(hero.name, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 3.dp)) {
                                    Box(Modifier.size(7.dp).clip(CircleShape).background(hero.primaryColor))
                                    Box(Modifier.size(7.dp).clip(CircleShape).background(hero.eyeColor))
                                }
                            }
                        }
                    }
                }
            }

            // All 8 Primary Master Sections + Quick Studio Row
            item {
                SectionHeader(
                    title = "CREATIVE UNIVERSE",
                    subtitle = "$savedArtCount saved drawings  •  $completedMissions/10 missions done",
                    accentColor = ElectricBlue
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HeroActionButton(
                        label = if (secretHeroUnlocked) "SECRET HERO UNLOCKED!" else "SECRET HERO ?",
                        subtitle = if (secretHeroUnlocked) "JNSP Shadow Legend • Sketch, Color & Quiz" else "Weekly Secret Code Challenge • Discover the Hidden Hero",
                        icon = if (secretHeroUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                        startColor = if (secretHeroUnlocked) Color(0xFF7C3AED) else Color(0xFF4C1D95),
                        endColor = if (secretHeroUnlocked) Color(0xFF4C1D95) else Color(0xFF1E1B4B),
                        onClick = onOpenSecretHero,
                        testTag = "btn_secret_hero"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeroActionButton(
                            label = "VIDEO LESSONS",
                            subtitle = "Step-by-Step Draw",
                            icon = Icons.Filled.PlayCircle,
                            startColor = Color(0xFFEA580C),
                            endColor = Color(0xFF9A3412),
                            onClick = onOpenVideoLessons,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_video_lessons"
                        )
                        HeroActionButton(
                            label = "JNSP CHANNEL",
                            subtitle = "Videos & YouTube",
                            icon = Icons.Filled.SmartDisplay,
                            startColor = Color(0xFFE11D48),
                            endColor = Color(0xFF881337),
                            onClick = onOpenChannel,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_jnsp_channel"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeroActionButton(
                            label = "SUPERHEROES",
                            subtitle = "${heroes.size} Heroes",
                            icon = Icons.Filled.Groups,
                            startColor = CrimsonRed,
                            endColor = Color(0xFFA01134),
                            onClick = onOpenHeroes,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_superhero_collection"
                        )
                        HeroActionButton(
                            label = "DRAWING",
                            subtitle = "Free Studio",
                            icon = Icons.Filled.Brush,
                            startColor = ElectricBlue,
                            endColor = Color(0xFF0A47C7),
                            onClick = onStartDrawing,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_start_drawing"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeroActionButton(
                            label = "COLORING",
                            subtitle = "Fill Inside Lines",
                            icon = Icons.Filled.Palette,
                            startColor = Color(0xFF7B3FE4),
                            endColor = Color(0xFF471B9C),
                            onClick = onOpenColoringStudio,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_coloring_studio"
                        )
                        HeroActionButton(
                            label = "HERO QUIZ",
                            subtitle = "Test Your Smarts",
                            icon = Icons.Filled.Quiz,
                            startColor = Color(0xFF00B8D4),
                            endColor = Color(0xFF005B8F),
                            onClick = onOpenQuiz,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_quiz"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeroActionButton(
                            label = "CREATE HERO",
                            subtitle = "Design Your Own",
                            icon = Icons.Filled.AddCircle,
                            startColor = NeonPink,
                            endColor = Color(0xFF8B1D7B),
                            onClick = onOpenCreateHero,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_create_hero"
                        )
                        HeroActionButton(
                            label = "20 WORLDS",
                            subtitle = "Explore & Space",
                            icon = Icons.Filled.Public,
                            startColor = Color(0xFF2563EB),
                            endColor = Color(0xFF4F46E5),
                            onClick = onOpenWorlds,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_worlds"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeroActionButton(
                            label = "MISSIONS",
                            subtitle = "$completedMissions/10 Done",
                            icon = Icons.Filled.Explore,
                            startColor = Color(0xFFFF9800),
                            endColor = Color(0xFFC2410C),
                            onClick = onOpenMissions,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_missions"
                        )
                        HeroActionButton(
                            label = "MY GALLERY",
                            subtitle = "$savedArtCount Artworks",
                            icon = Icons.Filled.Collections,
                            startColor = NeonGreen,
                            endColor = Color(0xFF0A7A4B),
                            onClick = onOpenGallery,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_gallery"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeroActionButton(
                            label = "3D STUDIO",
                            subtitle = "Spin & Armor",
                            icon = Icons.Filled.ViewInAr,
                            startColor = Color(0xFF0EA5E9),
                            endColor = Color(0xFF0369A1),
                            onClick = { onOpen3DStudio(HeroId.BLUE_MASTER) },
                            modifier = Modifier.weight(1f),
                            testTag = "btn_3d_studio"
                        )
                        HeroActionButton(
                            label = "MAGIC ART",
                            subtitle = "Neon & Glow",
                            icon = Icons.Filled.AutoAwesome,
                            startColor = Color(0xFF9333EA),
                            endColor = Color(0xFF581C87),
                            onClick = onOpenMagicArt,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_magic_art"
                        )
                    }
                    HeroActionButton(
                        label = "SETTINGS & BADGES",
                        subtitle = "Audio, canvas background, guide & rewards",
                        icon = Icons.Filled.Settings,
                        startColor = Color(0xFF283E7A),
                        endColor = Color(0xFF152147),
                        onClick = onOpenSettings,
                        testTag = "btn_settings"
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
