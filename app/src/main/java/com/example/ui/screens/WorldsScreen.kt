package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ExtendedCatalog
import com.example.data.model.MysteriousWorld
import com.example.data.model.SolarPoster
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary

@Composable
fun WorldsScreen(
    onOpenWorldDetail: (MysteriousWorld) -> Unit,
    onOpenSolarPoster: (SolarPoster) -> Unit,
    modifier: Modifier = Modifier
) {
    CosmicBackdrop(
        accentPrimary = ElectricBlue,
        accentSecondary = ShadowPurple,
        modifier = modifier
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "EXPLORE MYSTERIOUS WORLDS",
                        subtitle = "20 unique scenery-only worlds for inspiration & coloring",
                        accentColor = MechaCyan
                    )

                    // Solar System & Planets Learning Gallery Strip
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Public, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(18.dp))
                        Text("SOLAR SYSTEM & PLANETS", style = MaterialTheme.typography.labelLarge, color = RadiantGold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ExtendedCatalog.solarPosters, key = { it.id }) { poster ->
                            Surface(
                                onClick = { onOpenSolarPoster(poster) },
                                shape = RoundedCornerShape(16.dp),
                                color = CosmicSurface,
                                border = BorderStroke(1.2.dp, RadiantGold.copy(alpha = 0.65f)),
                                modifier = Modifier.width(168.dp).testTag("solar_card_${poster.id}")
                            ) {
                                Column {
                                    JsmdDrawableImage(
                                        resId = poster.imageRes,
                                        contentDescription = poster.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(98.dp)
                                    )
                                    Column(Modifier.padding(8.dp)) {
                                        Text(poster.title, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
                                        Text(
                                            if (poster.coloringRes != null) "Includes B&W Coloring!" else poster.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (poster.coloringRes != null) MechaCyan else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                }
            }

            items(ExtendedCatalog.mysteriousWorlds, key = { it.id }) { world ->
                Surface(
                    onClick = { onOpenWorldDetail(world) },
                    shape = RoundedCornerShape(20.dp),
                    color = CosmicSurface,
                    border = BorderStroke(1.3.dp, world.themeColor.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth().testTag("world_card_${world.id}")
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.35f)) {
                            MysteriousWorldScenery(world = world, modifier = Modifier.fillMaxSize())
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.6f),
                                modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                            ) {
                                Text(
                                    "#${world.number}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = world.accentColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(world.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(world.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Explore, contentDescription = null, tint = world.accentColor, modifier = Modifier.size(14.dp))
                                Text("Explore & Draw", style = MaterialTheme.typography.labelSmall, color = world.accentColor, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(10.dp)) }
        }
    }
}

/** Pure-scenery world renderer — zero embedded superheroes. */
@Composable
fun MysteriousWorldScenery(
    world: MysteriousWorld,
    modifier: Modifier = Modifier
) {
    if (world.sceneryRes != null) {
        JsmdDrawableImage(
            resId = world.sceneryRes,
            contentDescription = "${world.name} scenery",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            drawRect(Brush.verticalGradient(listOf(world.themeColor.copy(alpha = 0.55f), Color(0xFF0A1024), world.accentColor.copy(alpha = 0.3f))))
            when (world.id) {
                "neon_space_city" -> {
                    for (i in 0..8) {
                        val bx = i * (w / 8.5f)
                        val bh = h * (0.28f + (i % 3) * 0.16f)
                        drawRect(Color(0xFF0E1730), Offset(bx, h - bh), Size(w / 10f, bh))
                        drawRect(world.themeColor.copy(alpha = 0.7f), Offset(bx + 6f, h - bh + 12f), Size(4f, bh - 20f))
                    }
                }
                "fire_lava" -> {
                    drawRect(Brush.verticalGradient(listOf(Color(0xFF2D0A06), Color(0xFF7F1D1D), Color(0xFFFF6D00))))
                    val river = Path().apply {
                        moveTo(w * 0.35f, h * 0.4f); cubicTo(w * 0.6f, h * 0.6f, w * 0.2f, h * 0.8f, w * 0.65f, h)
                    }
                    drawPath(river, Color(0xFFFFD600), style = Stroke(24f))
                }
                "rainbow_art" -> {
                    val cols = listOf(Color(0xFFFF2A4B), Color(0xFFFF9800), Color(0xFFFFE042), Color(0xFF22E58B), Color(0xFF1E90FF), Color(0xFFA259FF))
                    cols.forEachIndexed { i, c ->
                        drawArc(c.copy(alpha = 0.8f), 180f, 180f, false, Offset(-w * 0.1f + i * 12f, h * 0.22f + i * 12f), Size(w * 1.2f - i * 24f, h * 1.1f), style = Stroke(12f))
                    }
                }
                "mysterious_portal" -> {
                    for (i in 0..5) {
                        drawCircle(if (i % 2 == 0) world.themeColor else world.accentColor, w * (0.08f + i * 0.065f), Offset(w / 2f, h / 2f), style = Stroke(6f))
                    }
                }
                "magical_waterfall" -> {
                    drawRect(Brush.verticalGradient(listOf(Color(0xFF075985), Color(0xFF0EA5E9), Color(0xFF022C22))))
                    for (i in 0..7) {
                        drawLine(Color.White.copy(alpha = 0.42f), Offset(w * (0.28f + i * 0.06f), 0f), Offset(w * (0.28f + i * 0.06f), h * 0.85f), 8f)
                    }
                }
                else -> {
                    for (i in 0..4) {
                        val px = w * (0.12f + i * 0.2f)
                        val peak = Path().apply {
                            moveTo(px - 36f, h); lineTo(px, h * (0.28f + (i % 2) * 0.18f)); lineTo(px + 36f, h); close()
                        }
                        drawPath(peak, world.themeColor.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}
