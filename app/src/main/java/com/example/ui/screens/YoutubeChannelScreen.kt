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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.ChannelVideoItem
import com.example.data.model.ExtendedCatalog
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.components.RawVideoPlayer
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary

@Composable
fun YoutubeChannelScreen(
    channelUrl: String,
    onVisitChannel: (String) -> Unit,
    onUpdateChannelUrl: (String) -> Unit,
    onReplayIntro: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var activeVideo by remember { mutableStateOf<ChannelVideoItem?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showEditUrl by remember { mutableStateOf(false) }
    var urlDraft by remember(channelUrl) { mutableStateOf(channelUrl) }

    CosmicBackdrop(
        accentPrimary = CrimsonRed,
        accentSecondary = ElectricBlue,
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("channel_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                        }
                        Column {
                            Text("JNSP GAMES & ADVENTURES", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text("Official Channel & Gaming Clips", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                        }
                    }
                    IconButton(onClick = { showEditUrl = true }, modifier = Modifier.testTag("edit_channel_url_btn")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit channel link", tint = RadiantGold)
                    }
                }
            }

            // Channel Identity Card
            item {
                GlowingCard(accentColor = CrimsonRed) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        JsmdDrawableImage(
                            resId = R.drawable.img_jsmd_icon,
                            contentDescription = "JNSP Games & Adventures Logo",
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(18.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("JNSP GAMES & ADVENTURES", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("@superlokjnspvideos", style = MaterialTheme.typography.bodySmall, color = MechaCyan)
                            Text("Official JSMD superhero drawing tutorials, intros, and gaming adventures.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onVisitChannel(channelUrl) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("visit_youtube_channel_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("VISIT CHANNEL", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onReplayIntro,
                            colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp).testTag("replay_intro_btn")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("INTRO")
                        }
                    }
                }
            }

            item {
                Text("FEATURED JNSP VIDEOS", style = MaterialTheme.typography.titleMedium, color = RadiantGold, modifier = Modifier.padding(top = 4.dp))
            }

            items(ExtendedCatalog.channelVideos, key = { it.id }) { clip ->
                val isPlayingHere = activeVideo?.id == clip.id && !isFullscreen
                GlowingCard(accentColor = if (isPlayingHere) MechaCyan else ElectricBlue.copy(alpha = 0.6f)) {
                    if (isPlayingHere) {
                        RawVideoPlayer(
                            videoRes = clip.videoRes,
                            autoPlay = true,
                            showControls = true,
                            isFullscreen = false,
                            onToggleFullscreen = { isFullscreen = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { activeVideo = clip; isFullscreen = false }
                        ) {
                            JsmdDrawableImage(
                                resId = clip.thumbnailRes,
                                contentDescription = clip.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))))
                            )
                            Surface(
                                shape = CircleShape,
                                color = CrimsonRed.copy(alpha = 0.92f),
                                modifier = Modifier.align(Alignment.Center).size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.PlayCircle, contentDescription = "Play video", tint = Color.White, modifier = Modifier.size(34.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(clip.title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(clip.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }

    if (isFullscreen && activeVideo != null) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            RawVideoPlayer(
                videoRes = activeVideo!!.videoRes,
                autoPlay = true,
                showControls = true,
                isFullscreen = true,
                onToggleFullscreen = { isFullscreen = false },
                modifier = Modifier.fillMaxSize().background(Color.Black)
            )
        }
    }

    if (showEditUrl) {
        AlertDialog(
            onDismissRequest = { showEditUrl = false },
            containerColor = CosmicSurface,
            title = { Text("Edit Official Channel URL", color = MechaCyan, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = urlDraft,
                    onValueChange = { urlDraft = it },
                    label = { Text("YouTube Channel URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (urlDraft.trim().startsWith("http")) onUpdateChannelUrl(urlDraft.trim())
                    showEditUrl = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditUrl = false }) { Text("Cancel") } }
        )
    }
}
