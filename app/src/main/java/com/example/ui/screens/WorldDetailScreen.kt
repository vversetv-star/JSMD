package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MysteriousWorld
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.drawing.DrawingVersion
import com.example.ui.drawing.TemplateGenerator
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.TextSecondary

@Composable
fun WorldDetailScreen(
    world: MysteriousWorld,
    onDrawLandscape: (MysteriousWorld, useColoringTemplate: Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var showBwTemplate by remember { mutableStateOf(false) }
    var bwBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loadingBw by remember { mutableStateOf(false) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(showBwTemplate, world.id) {
        if (showBwTemplate && (world.coloringTemplateRes != null || world.sceneryRes != null)) {
            loadingBw = true
            bwBitmap = if (world.coloringTemplateRes != null) {
                TemplateGenerator.loadSourceBitmap(context, world.coloringTemplateRes, null)
            } else {
                TemplateGenerator.renderVersionCached(
                    context, "world_${world.id}", world.sceneryRes, null, DrawingVersion.COLORING_BW, transparentBg = false
                )
            }
            loadingBw = false
        }
    }

    CosmicBackdrop(
        accentPrimary = world.themeColor,
        accentSecondary = world.accentColor,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Text(world.name.uppercase(), style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
                IconButton(onClick = { zoom = 1f; offset = Offset.Zero }) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = "Reset zoom", tint = MechaCyan)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showBwTemplate,
                    onClick = { showBwTemplate = false },
                    label = { Text("Full Scenery") },
                    modifier = Modifier.weight(1f).height(48.dp)
                )
                FilterChip(
                    selected = showBwTemplate,
                    onClick = { showBwTemplate = true },
                    label = { Text("B&W Template") },
                    modifier = Modifier.weight(1f).height(48.dp)
                )
            }

            // Full-Screen Zoomable Environment Viewer
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (showBwTemplate) Color.White else Color(0xFF050814),
                border = BorderStroke(1.5.dp, world.themeColor),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(22.dp))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoomChange, _ ->
                                zoom = (zoom * zoomChange).coerceIn(1f, 3.8f)
                                offset = if (zoom <= 1.05f) Offset.Zero else offset + pan
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (showBwTemplate) {
                        if (loadingBw) {
                            CircularProgressIndicator(color = world.themeColor)
                        } else if (bwBitmap != null) {
                            Image(
                                bitmap = bwBitmap!!.asImageBitmap(),
                                contentDescription = "${world.name} B&W coloring page",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { scaleX = zoom; scaleY = zoom; translationX = offset.x; translationY = offset.y }
                            )
                        } else {
                            Text("Tap Color Template to sketch this landscape!", color = Color.DarkGray)
                        }
                    } else {
                        MysteriousWorldScenery(
                            world = world,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { scaleX = zoom; scaleY = zoom; translationX = offset.x; translationY = offset.y }
                        )
                    }
                }
            }

            GlowingCard(
                accentColor = world.themeColor,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(world.subtitle, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Atmosphere: ${world.atmosphere}  •  Pinch to zoom into scenery details.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onDrawLandscape(world, false) },
                            colors = ButtonDefaults.buttonColors(containerColor = world.themeColor, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Brush, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("DRAW WORLD", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { onDrawLandscape(world, true) },
                            border = BorderStroke(1.2.dp, world.accentColor),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("COLOR B&W", style = MaterialTheme.typography.labelSmall, color = world.accentColor)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
