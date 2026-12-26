package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.ExtendedCatalog
import com.example.data.model.LibraryHero
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.components.RawVideoPlayer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary

/**
 * VIDEO DRAWING LESSONS hub:
 * - Plays real uploaded drawing lesson videos with Play/Pause, Replay, and Fullscreen controls.
 * - Includes DRAW THIS HERO and COLOR THIS HERO action buttons.
 * - Shows honest "Coming Soon" labels for heroes whose video lessons are not yet uploaded.
 */
@Composable
fun VideoLessonsScreen(
    heroes: List<LibraryHero>,
    onDrawHero: (LibraryHero) -> Unit,
    onColorHero: (LibraryHero) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var playingLessonId by remember { mutableStateOf<String?>(null) }
    var fullscreenVideoRes by remember { mutableStateOf<Int?>(null) }

    val availableLessons = remember(heroes) {
        ExtendedCatalog.videoLessons.filter { it.videoRes != null }
    }
    val comingSoonHeroes = remember(heroes) {
        heroes.filter { it.lessonVideoRes == null }
    }

    CosmicBackdrop(
        accentPrimary = ElectricBlue,
        accentSecondary = NeonGreen,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lessons_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Column {
                        Text("VIDEO DRAWING LESSONS", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("Step-by-step superhero tutorials", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                    }
                }
            }

            item {
                Text("AVAILABLE NOW", style = MaterialTheme.typography.titleMedium, color = NeonGreen)
            }

            items(availableLessons, key = { it.id }) { lesson ->
                val targetHero = heroes.firstOrNull { it.id == lesson.heroId }
                val isPlaying = playingLessonId == lesson.id && fullscreenVideoRes == null
                GlowingCard(accentColor = MechaCyan) {
                    if (isPlaying && lesson.videoRes != null) {
                        RawVideoPlayer(
                            videoRes = lesson.videoRes,
                            autoPlay = true,
                            showControls = true,
                            isFullscreen = false,
                            onToggleFullscreen = { fullscreenVideoRes = lesson.videoRes },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(9f / 10f)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { playingLessonId = lesson.id }
                        ) {
                            lesson.thumbnailRes?.let { thumb ->
                                JsmdDrawableImage(
                                    resId = thumb,
                                    contentDescription = lesson.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
                            )
                            Surface(
                                shape = CircleShape,
                                color = ElectricBlue.copy(alpha = 0.92f),
                                modifier = Modifier.align(Alignment.Center).size(58.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.PlayCircle, contentDescription = "Play lesson", tint = Color.White, modifier = Modifier.size(36.dp))
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = NeonGreen,
                                modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                            ) {
                                Text(lesson.difficulty, style = MaterialTheme.typography.labelSmall, color = Color(0xFF042614), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(lesson.heroName, style = MaterialTheme.typography.labelLarge, color = MechaCyan)
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(lesson.stepsSummary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    if (targetHero != null) {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { onDrawHero(targetHero) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("lesson_draw_btn")
                            ) {
                                Icon(Icons.Filled.Draw, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("DRAW HERO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onColorHero(targetHero) },
                                colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("lesson_color_btn")
                            ) {
                                Icon(Icons.Filled.Brush, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("COLOR HERO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text("COMING SOON LESSONS", style = MaterialTheme.typography.titleMedium, color = RadiantGold)
                Text("You can still draw and color every hero right now using their uploaded sketch!", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }

            items(comingSoonHeroes, key = { "soon_${it.id}" }) { hero ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, hero.primaryColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                        ) {
                            val res = hero.sketchRes ?: hero.portraitRes
                            if (res != null) {
                                JsmdDrawableImage(
                                    resId = res,
                                    contentDescription = hero.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(3.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(hero.name, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(14.dp))
                                Text("Video Lesson Coming Soon", style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                            }
                        }
                        IconButton(onClick = { onDrawHero(hero) }) {
                            Icon(Icons.Filled.Draw, contentDescription = "Draw ${hero.name}", tint = MechaCyan)
                        }
                        IconButton(onClick = { onColorHero(hero) }) {
                            Icon(Icons.Filled.Brush, contentDescription = "Color ${hero.name}", tint = ShadowPurple)
                        }
                    }
                }
            }
        }
    }

    if (fullscreenVideoRes != null) {
        Dialog(
            onDismissRequest = { fullscreenVideoRes = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            RawVideoPlayer(
                videoRes = fullscreenVideoRes!!,
                autoPlay = true,
                showControls = true,
                isFullscreen = true,
                onToggleFullscreen = { fullscreenVideoRes = null },
                modifier = Modifier.fillMaxSize().background(Color.Black)
            )
        }
    }
}
