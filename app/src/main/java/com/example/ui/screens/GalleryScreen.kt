package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.SavedArtworkEntity
import com.example.data.model.HeroId
import com.example.data.model.JnspCatalog
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GalleryScreen(
    artworks: List<SavedArtworkEntity>,
    unlockedAchievementIds: Set<String>,
    savedFusions: List<com.example.data.model.SavedFusion> = emptyList(),
    onDeleteFusion: (String) -> Unit = {},
    onOpenFusionLab: () -> Unit = {},
    onStartDrawing: () -> Unit,
    onEditArtwork: (SavedArtworkEntity) -> Unit,
    onRenameArtwork: (id: Long, newTitle: String, collection: String) -> Unit,
    onDeleteArtwork: (SavedArtworkEntity) -> Unit,
    onExportArtwork: (SavedArtworkEntity) -> Unit,
    onShareArtwork: (SavedArtworkEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCollection by remember { mutableStateOf("All") }
    var renameTarget by remember { mutableStateOf<SavedArtworkEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<SavedArtworkEntity?>(null) }

    val collections = remember(artworks) {
        listOf("All") + artworks.map { it.collectionName }.distinct().sorted()
    }
    val filteredArtworks = remember(artworks, selectedCollection) {
        if (selectedCollection == "All") artworks else artworks.filter { it.collectionName == selectedCollection }
    }
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    CosmicBackdrop(
        accentPrimary = NeonGreen,
        accentSecondary = ElectricBlue,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                SectionHeader(
                    title = "MY UNIVERSE GALLERY",
                    subtitle = "${artworks.size} artworks  •  ${savedFusions.size} fusions  •  ${unlockedAchievementIds.size}/${JnspCatalog.achievements.size} badges",
                    accentColor = NeonGreen
                )
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CosmicSurface.copy(alpha = 0.85f),
                contentColor = MechaCyan
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("ARTWORKS", style = MaterialTheme.typography.labelSmall) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("FUSIONS (${savedFusions.size})", style = MaterialTheme.typography.labelSmall) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("BADGES", style = MaterialTheme.typography.labelSmall) }
                )
            }

            if (selectedTab == 0) {
                if (artworks.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlowingCard(accentColor = ElectricBlue) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(12.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Palette,
                                    contentDescription = null,
                                    tint = MechaCyan,
                                    modifier = Modifier.size(64.dp)
                                )
                                Text(
                                    "Your Superhero Gallery is Ready!",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    "Draw Blue Master, Red Master, Mecha Destroyer, or Dark Warrior and tap Save to build your personal art collection.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = onStartDrawing,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(48.dp).testTag("gallery_empty_draw_btn")
                                ) {
                                    Icon(Icons.Filled.Brush, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("CREATE FIRST ARTWORK", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(collections) { col ->
                            FilterChip(
                                selected = selectedCollection == col,
                                onClick = { selectedCollection = col },
                                label = { Text(col) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredArtworks, key = { it.id }) { art ->
                            val hero = JnspCatalog.hero(HeroId.fromKey(art.heroId))
                            Surface(
                                onClick = { onEditArtwork(art) },
                                shape = RoundedCornerShape(18.dp),
                                color = CosmicSurface,
                                border = BorderStroke(1.3.dp, hero.primaryColor.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(0.9f)
                                            .background(Color.White)
                                    ) {
                                        AsyncImage(
                                            model = File(art.imagePath),
                                            contentDescription = art.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = art.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${art.collectionName} • ${dateFormat.format(Date(art.updatedAt))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            IconButton(onClick = { renameTarget = art }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Rename artwork", tint = MechaCyan, modifier = Modifier.size(20.dp))
                                            }
                                            IconButton(onClick = { onExportArtwork(art) }) {
                                                Icon(Icons.Filled.Download, contentDescription = "Export PNG", tint = NeonGreen, modifier = Modifier.size(20.dp))
                                            }
                                            IconButton(onClick = { onShareArtwork(art) }) {
                                                Icon(Icons.Filled.Share, contentDescription = "Share artwork", tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                            IconButton(onClick = { deleteTarget = art }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete artwork", tint = Color(0xFFFF5A70), modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                if (savedFusions.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        GlowingCard(accentColor = ElectricBlue) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Filled.EmojiEvents, null, tint = RadiantGold, modifier = Modifier.size(56.dp))
                                Text("No Saved Fusions Yet", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                Text("Combine heroes in the Hero Power Fusion Lab to collect them here!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
                                Button(onClick = onOpenFusionLab, shape = RoundedCornerShape(14.dp), modifier = Modifier.height(48.dp)) {
                                    Text("OPEN FUSION LAB")
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(savedFusions, key = { it.id }) { fusion ->
                            GlowingCard(accentColor = fusion.primaryColor) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    FusionOrbBadge(fusion, sizeDp = 52)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fusion.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(fusion.parentNames.joinToString(" + "), style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                                        Text("Energy ${fusion.energyRating} • Speed ${fusion.speed}", style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                                    }
                                    IconButton(onClick = { onDeleteFusion(fusion.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete fusion", tint = Color(0xFFFF5A70))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(JnspCatalog.achievements, key = { it.id }) { badge ->
                        val unlocked = unlockedAchievementIds.contains(badge.id)
                        GlowingCard(
                            accentColor = if (unlocked) badge.color else Color(0xFF334166)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) badge.color.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = if (unlocked) badge.color else TextSecondary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(badge.title, style = MaterialTheme.typography.titleMedium, color = if (unlocked) Color.White else TextSecondary, fontWeight = FontWeight.Bold)
                                    Text(badge.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = if (unlocked) RadiantGold else TextSecondary, modifier = Modifier.size(16.dp))
                                    Text("${badge.starsValue}", style = MaterialTheme.typography.labelLarge, color = if (unlocked) RadiantGold else TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        var newTitle by remember(target.id) { mutableStateOf(target.title) }
        var newCollection by remember(target.id) { mutableStateOf(target.collectionName) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = CosmicSurface,
            title = { Text("Rename Artwork", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = newCollection, onValueChange = { newCollection = it }, label = { Text("Collection") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRenameArtwork(target.id, newTitle, newCollection)
                    renameTarget = null
                }) { Text("UPDATE") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = CosmicSurface,
            title = { Text("Delete \"${target.title}\"?", color = Color.White) },
            text = { Text("This removes the drawing from your device gallery.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteArtwork(target)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2A4B))
                ) { Text("DELETE") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Keep", color = TextPrimary) } }
        )
    }
}
