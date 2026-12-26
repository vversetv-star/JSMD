package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.data.model.AdventureMission
import com.example.data.model.JnspCatalog
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.components.StarCounterPill
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary

@Composable
fun MissionsScreen(
    completedMissionIds: Set<String>,
    dailyCompletedIds: Set<String> = emptySet(),
    totalStars: Int,
    onStartMission: (AdventureMission) -> Unit,
    onStartDailyChallenge: (com.example.data.model.DailyChallengeAction) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val completedCount = completedMissionIds.size
    val totalCount = JnspCatalog.missions.size

    CosmicBackdrop(
        accentPrimary = RadiantGold,
        accentSecondary = ShadowPurple,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("missions_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Text("MISSIONS & CHALLENGES", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
                StarCounterPill(stars = totalStars)
            }

            // Progress Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CosmicSurfaceElevated.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hero Art Progress", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("$completedCount / $totalCount Done", style = MaterialTheme.typography.labelLarge, color = RadiantGold)
                    }
                    LinearProgressIndicator(
                        progress = { if (totalCount == 0) 0f else completedCount.toFloat() / totalCount },
                        color = RadiantGold,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Text("TODAY'S DAILY CHALLENGES", style = MaterialTheme.typography.titleMedium, color = MechaCyan, fontWeight = FontWeight.Bold)
                }
                items(com.example.data.model.UniverseCatalog.dailyMissions, key = { it.id }) { dm ->
                    val done = dailyCompletedIds.contains(dm.id)
                    GlowingCard(accentColor = if (done) NeonGreen else MechaCyan) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(dm.title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    if (done) Icon(Icons.Filled.CheckCircle, null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                                }
                                Text(dm.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("+${dm.starsReward} Stars", style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onStartDailyChallenge(dm.action) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (done) NeonGreen else MechaCyan,
                                    contentColor = Color(0xFF041426)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) { Text(if (done) "DONE" else "GO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("ADVENTURE MISSIONS", style = MaterialTheme.typography.titleMedium, color = RadiantGold, fontWeight = FontWeight.Bold)
                }
                items(JnspCatalog.missions, key = { it.id }) { mission ->
                    val hero = JnspCatalog.hero(mission.heroId)
                    val isDone = completedMissionIds.contains(mission.id)
                    GlowingCard(
                        accentColor = if (isDone) NeonGreen else hero.primaryColor
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            ) {
                                JsmdDrawableImage(
                                    resId = hero.portraitRes,
                                    contentDescription = "${hero.name} mission artwork",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "MISSION ${mission.number}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isDone) NeonGreen else MechaCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isDone) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = NeonGreen, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(
                                    text = mission.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = mission.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(16.dp))
                                        Text("+${mission.starsReward} • ${mission.badgeName}", style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                                    }
                                    Button(
                                        onClick = { onStartMission(mission) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isDone) NeonGreen else hero.primaryColor,
                                            contentColor = if (isDone) Color(0xFF042614) else Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier.height(48.dp).testTag("mission_start_${mission.id}")
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isDone) "REPLAY" else "START", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}
