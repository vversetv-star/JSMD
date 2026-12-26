package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.LibraryHero
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun HeroesScreen(
    heroes: List<LibraryHero>,
    secretUnlocked: Boolean = false,
    onOpenHeroDetail: (LibraryHero) -> Unit,
    onDrawHero: (LibraryHero) -> Unit = {},
    onColorHero: (LibraryHero) -> Unit,
    onUploadNewHero: (name: String, uri: Uri) -> Unit,
    onOpenCreateHero: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenVideoLessons: () -> Unit = {},
    onOpenSecretHero: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var filterTab by remember { mutableIntStateOf(0) } // 0=All, 1=Original 4, 2=Extended, 3=Created
    var searchQuery by remember { mutableStateOf("") }
    var pendingUploadUri by remember { mutableStateOf<Uri?>(null) }
    var newHeroName by remember { mutableStateOf("") }
    var showMasterSheet by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pendingUploadUri = uri
            newHeroName = ""
        }
    }

    val filtered = remember(heroes, filterTab, searchQuery) {
        heroes.filter { h ->
            val tabOk = when (filterTab) {
                1 -> h.isOriginalCore
                2 -> !h.isUserCreated && (h.customImagePath != null || !h.isOriginalCore)
                3 -> h.isUserCreated
                else -> true
            }
            val queryOk = searchQuery.isBlank() ||
                h.name.contains(searchQuery, ignoreCase = true) ||
                h.heroType.contains(searchQuery, ignoreCase = true)
            tabOk && queryOk
        }
    }

    CosmicBackdrop(
        accentPrimary = ElectricBlue,
        accentSecondary = ShadowPurple,
        modifier = modifier
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "MY SUPERHERO COLLECTION",
                        subtitle = "${heroes.size} heroes • Original portraits, real sketches & coloring",
                        accentColor = MechaCyan
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("upload_hero_photo_btn")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("UPLOAD HERO", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = onOpenCreateHero,
                            border = BorderStroke(1.2.dp, RadiantGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RadiantGold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("heroes_create_own_btn")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("CREATE HERO", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = onOpenQuiz,
                            border = BorderStroke(1.2.dp, MechaCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MechaCyan),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp).testTag("heroes_quiz_btn")
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = "Superhero Quiz", modifier = Modifier.size(18.dp))
                        }
                    }

                    // Quick Hubs Row: Master Sketch Sheet, Video Lessons, Secret Hero Discovery
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { showMasterSheet = true },
                                leadingIcon = { Icon(Icons.Filled.GridView, null, modifier = Modifier.size(16.dp), tint = MechaCyan) },
                                label = { Text("Sketch Sheet", style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(48.dp).testTag("heroes_master_sheet_btn")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = onOpenVideoLessons,
                                leadingIcon = { Icon(Icons.Filled.PlayCircle, null, modifier = Modifier.size(16.dp), tint = Color(0xFFFF5252)) },
                                label = { Text("Video Lessons", style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(48.dp).testTag("heroes_video_lessons_btn")
                            )
                        }
                        item {
                            FilterChip(
                                selected = secretUnlocked,
                                onClick = onOpenSecretHero,
                                leadingIcon = {
                                    Icon(
                                        if (secretUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                        null,
                                        modifier = Modifier.size(16.dp),
                                        tint = RadiantGold
                                    )
                                },
                                label = {
                                    Text(
                                        if (secretUnlocked) "Secret Unlocked!" else "Secret Hero ?",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.height(48.dp).testTag("heroes_secret_btn")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                        placeholder = { Text("Search heroes...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val tabs = listOf("All (${heroes.size})", "Original 4", "Extended", "Created")
                        items(tabs.size) { idx ->
                            FilterChip(
                                selected = filterTab == idx,
                                onClick = { filterTab = idx },
                                label = { Text(tabs[idx], style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { hero ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CosmicSurface,
                    border = BorderStroke(1.4.dp, hero.primaryColor.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_hero_${hero.id}")
                        .clickable { onOpenHeroDetail(hero) }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.95f)
                                .background(
                                    Brush.verticalGradient(listOf(hero.primaryColor.copy(alpha = 0.35f), Color(0xFF060A18)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                !hero.customImagePath.isNullOrBlank() && File(hero.customImagePath).exists() -> {
                                    AsyncImage(
                                        model = File(hero.customImagePath),
                                        contentDescription = hero.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                hero.portraitRes != null -> {
                                    JsmdDrawableImage(
                                        resId = hero.portraitRes,
                                        contentDescription = hero.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                hero.customSpec != null -> {
                                    CustomHeroAvatar(spec = hero.customSpec, modifier = Modifier.fillMaxSize().padding(12.dp))
                                }
                            }

                            if (hero.isOriginalCore) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = RadiantGold.copy(alpha = 0.92f),
                                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                                ) {
                                    Text(
                                        "ORIGINAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF1A1200),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (hero.isSecretHero) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF7C3AED).copy(alpha = 0.94f),
                                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                                ) {
                                    Text(
                                        "SECRET",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (hero.isUserCreated) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MechaCyan.copy(alpha = 0.92f),
                                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                                ) {
                                    Text(
                                        "CUSTOM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF042029),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (hero.lessonVideoRes != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFE11D48).copy(alpha = 0.92f),
                                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                ) {
                                    Icon(Icons.Filled.PlayCircle, contentDescription = "Video lesson available", tint = Color.White, modifier = Modifier.padding(3.dp).size(14.dp))
                                }
                            }
                        }

                        // Name clearly displayed underneath portrait
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = hero.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = hero.heroType,
                                style = MaterialTheme.typography.labelSmall,
                                color = hero.secondaryColor,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { onDrawHero(hero) },
                                    border = BorderStroke(1.dp, MechaCyan),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MechaCyan),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("DRAW", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                                Button(
                                    onClick = { onColorHero(hero) },
                                    colors = ButtonDefaults.buttonColors(containerColor = hero.primaryColor, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Brush, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("COLOR", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(10.dp)) }
        }
    }

    pendingUploadUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingUploadUri = null },
            containerColor = CosmicSurface,
            title = { Text("Add New Superhero", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Uploaded hero preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp))
                    )
                    OutlinedTextField(
                        value = newHeroName,
                        onValueChange = { newHeroName = it },
                        label = { Text("Superhero Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "The app will automatically create Original, B&W Coloring, Easy, Detailed, and Sketch templates from this image!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUploadNewHero(newHeroName.trim().ifEmpty { "My New Hero" }, uri)
                        pendingUploadUri = null
                    }
                ) { Text("GENERATE & ADD") }
            },
            dismissButton = {
                TextButton(onClick = { pendingUploadUri = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    if (showMasterSheet) {
        var sheetScale by remember { mutableFloatStateOf(1f) }
        var sheetOffset by remember { mutableStateOf(Offset.Zero) }
        AlertDialog(
            onDismissRequest = { showMasterSheet = false },
            containerColor = Color.White,
            title = { Text("JNSP Master Sketch Sheet", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                sheetScale = (sheetScale * zoom).coerceIn(1f, 4f)
                                sheetOffset = if (sheetScale <= 1.05f) Offset.Zero else sheetOffset + pan
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_sketch_master_sheet),
                        contentDescription = "JNSP superhero master sketch sheet",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = sheetScale
                                scaleY = sheetScale
                                translationX = sheetOffset.x
                                translationY = sheetOffset.y
                            }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showMasterSheet = false }) { Text("Close") }
            }
        )
    }
}
