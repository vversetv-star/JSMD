package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UniverseCatalog
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.StarCounterPill
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary

/**
 * Dedicated ACHIEVEMENTS & REWARDS screen tracking real progress across drawing,
 * coloring, Superpower Arena, Fusion Lab, Quizzes, Mini Games, Daily Challenges,
 * Video Lessons, and Secret Hero discovery.
 */
@Composable
fun AchievementsScreen(
    artworksCount: Int,
    arenaTestsCount: Int,
    fusionsCount: Int,
    quizCount: Int,
    miniGamesCount: Int,
    dailyCompletedCount: Int,
    lessonsCompletedCount: Int,
    secretHeroUnlocked: Boolean,
    totalStars: Int,
    animationsEnabled: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    fun progressFor(id: String): Int = when (id) {
        "ach_first_draw" -> artworksCount
        "ach_master_artist" -> artworksCount
        "ach_coloring_champ" -> artworksCount
        "ach_power_explorer" -> arenaTestsCount
        "ach_fusion_creator" -> fusionsCount
        "ach_fusion_scientist" -> fusionsCount
        "ach_quiz_master" -> quizCount
        "ach_arcade_star" -> miniGamesCount
        "ach_daily_winner" -> dailyCompletedCount
        "ach_lesson_learner" -> lessonsCompletedCount
        "ach_secret_finder" -> if (secretHeroUnlocked) 1 else 0
        else -> 0
    }

    val unlockedCount = UniverseCatalog.achievements.count { progressFor(it.id) >= it.goal }

    CosmicBackdrop(
        accentPrimary = RadiantGold,
        accentSecondary = ShadowPurple,
        animate = animationsEnabled && !reducedMotion,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("achievements_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Column {
                        Text("ACHIEVEMENTS & REWARDS", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        Text("$unlockedCount / ${UniverseCatalog.achievements.size} Unlocked", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                    }
                }
                StarCounterPill(stars = totalStars)
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(UniverseCatalog.achievements, key = { it.id }) { ach ->
                    val current = progressFor(ach.id).coerceAtMost(ach.goal)
                    val unlocked = current >= ach.goal
                    val accent = if (unlocked) Color(ach.accentHex) else Color(0xFF475569)

                    GlowingCard(accentColor = accent) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked) accent else TextSecondary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(ach.title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Icon(Icons.Filled.Star, null, tint = if (unlocked) RadiantGold else TextSecondary, modifier = Modifier.size(16.dp))
                                        Text("+${ach.starsValue}", style = MaterialTheme.typography.labelLarge, color = if (unlocked) RadiantGold else TextSecondary)
                                    }
                                }
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Spacer(Modifier.height(2.dp))
                                LinearProgressIndicator(
                                    progress = { if (ach.goal == 0) 1f else current.toFloat() / ach.goal },
                                    color = if (unlocked) NeonGreen else accent,
                                    trackColor = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Text(
                                    if (unlocked) "UNLOCKED!" else "$current / ${ach.goal} progress",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) NeonGreen else MechaCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
