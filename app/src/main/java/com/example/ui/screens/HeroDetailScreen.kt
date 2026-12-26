package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.HeroOverrideEntity
import com.example.data.local.SavedArtworkEntity
import com.example.data.model.LibraryHero
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.RawVideoPlayer
import com.example.ui.components.SectionHeader
import com.example.ui.drawing.DrawingVersion
import com.example.ui.drawing.TemplateGenerator
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun HeroDetailScreen(
    hero: LibraryHero,
    heroArtworks: List<SavedArtworkEntity>,
    onDrawHero: (LibraryHero) -> Unit = {},
    onColorWithVersion: (LibraryHero, DrawingVersion) -> Unit,
    onOpen3DStudio: (LibraryHero) -> Unit,
    onOpenQuiz: () -> Unit,
    onSaveOverride: (HeroOverrideEntity) -> Unit,
    onReplacePhoto: (heroId: String, uri: Uri) -> Unit,
    onDeleteCustomHero: (heroId: String) -> Unit,
    onOpenArtwork: (SavedArtworkEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var selectedVersion by remember { mutableStateOf(DrawingVersion.ORIGINAL) }
    var generatedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loadingTemplate by remember { mutableStateOf(false) }
    var showZoomDialog by remember { mutableStateOf(false) }
    var zoomSketchOnly by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var playLessonInline by remember { mutableStateOf(false) }
    var fullscreenLesson by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onReplacePhoto(hero.id, uri)
    }

    LaunchedEffect(hero.id, hero.customImagePath, selectedVersion) {
        loadingTemplate = true
        generatedBitmap = TemplateGenerator.renderVersionCached(
            context = context,
            cacheKey = "${hero.id}_${hero.customImagePath?.hashCode() ?: 0}",
            drawableRes = hero.portraitRes,
            filePath = hero.customImagePath,
            version = selectedVersion,
            transparentBg = false
        )
        loadingTemplate = false
    }

    CosmicBackdrop(
        accentPrimary = hero.primaryColor,
        accentSecondary = hero.secondaryColor,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("hero_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Text(
                        hero.name.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row {
                    IconButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.testTag("hero_replace_photo_btn")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Upload hero reference photo", tint = MechaCyan)
                    }
                    IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("hero_edit_info_btn")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit hero info", tint = RadiantGold)
                    }
                    if (hero.isUserCreated) {
                        IconButton(onClick = { onDeleteCustomHero(hero.id); onBack() }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete custom hero", tint = Color(0xFFFF5A70))
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // 3 MAIN MODES: A (View Original), B (Draw Sketch), C (Color Sketch)
                item {
                    Text(
                        "CHOOSE A MODE",
                        style = MaterialTheme.typography.labelLarge,
                        color = MechaCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                selectedVersion = DrawingVersion.ORIGINAL
                                zoomSketchOnly = false
                                showZoomDialog = true
                            },
                            border = BorderStroke(1.2.dp, hero.secondaryColor),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("mode_a_view_btn")
                        ) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("VIEW", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                        Button(
                            onClick = { onDrawHero(hero) },
                            colors = ButtonDefaults.buttonColors(containerColor = MechaCyan, contentColor = Color(0xFF031926)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("mode_b_draw_btn")
                        ) {
                            Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("DRAW", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Button(
                            onClick = { onColorWithVersion(hero, DrawingVersion.COLORING_BW) },
                            colors = ButtonDefaults.buttonColors(containerColor = hero.primaryColor, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("mode_c_color_btn")
                        ) {
                            Icon(Icons.Filled.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("COLOR", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }

                // Real Uploaded Pencil Sketch Card (large, clear, tap to zoom)
                if (hero.sketchRes != null) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "OFFICIAL PENCIL SKETCH",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Tap to zoom",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color.White,
                                border = BorderStroke(1.8.dp, MechaCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.05f)
                                    .clickable {
                                        zoomSketchOnly = true
                                        showZoomDialog = true
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Image(
                                        painter = painterResource(hero.sketchRes),
                                        contentDescription = "${hero.name} official pencil sketch",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize().padding(10.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            zoomSketchOnly = true
                                            showZoomDialog = true
                                        },
                                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                                    ) {
                                        Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom pencil sketch", tint = Color(0xFF0F172A))
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF0F172A).copy(alpha = 0.8f),
                                        modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                                    ) {
                                        Text(
                                            "${hero.name} • Reference Sketch",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Step-by-Step Video Drawing Lesson Section (real Cyber Hero video or honest Coming Soon)
                item {
                    GlowingCard(accentColor = if (hero.lessonVideoRes != null) Color(0xFFFF5252) else MechaCyan) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    if (hero.lessonVideoRes != null) Icons.Filled.PlayCircle else Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = if (hero.lessonVideoRes != null) Color(0xFFFF5252) else RadiantGold
                                )
                                Text(
                                    "STEP-BY-STEP VIDEO LESSON",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (hero.lessonVideoRes != null) {
                                if (playLessonInline) {
                                    RawVideoPlayer(
                                        videoRes = hero.lessonVideoRes,
                                        autoPlay = true,
                                        showControls = true,
                                        onToggleFullscreen = { fullscreenLesson = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.Black)
                                            .clickable { playLessonInline = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(R.drawable.img_thumb_lesson_cyber),
                                            contentDescription = "${hero.name} lesson thumbnail",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color.Black.copy(alpha = 0.65f),
                                            border = BorderStroke(2.dp, Color.White)
                                        ) {
                                            Icon(
                                                Icons.Filled.PlayCircle,
                                                contentDescription = "Play video lesson",
                                                tint = Color.White,
                                                modifier = Modifier.padding(10.dp).size(40.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    "Follow the 8-step guided tutorial, then tap Draw or Color above!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF0F172A),
                                    border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = RadiantGold)
                                        Column {
                                            Text("Video Lesson Coming Soon", style = MaterialTheme.typography.labelLarge, color = RadiantGold)
                                            Text(
                                                "Use the official pencil sketch above to draw or color ${hero.name} today!",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 5 Drawing Versions Switcher (preserved from v2)
                item {
                    Text(
                        "ORIGINAL & AUTO-GENERATED TEMPLATES",
                        style = MaterialTheme.typography.labelLarge,
                        color = MechaCyan
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DrawingVersion.entries) { ver ->
                            FilterChip(
                                selected = selectedVersion == ver,
                                onClick = { selectedVersion = ver },
                                label = { Text(ver.shortLabel) },
                                modifier = Modifier.height(48.dp).testTag("tpl_ver_${ver.name}")
                            )
                        }
                    }
                }

                // Live Preview Card for Selected Drawing Version
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (selectedVersion == DrawingVersion.ORIGINAL) Color(0xFF060A18) else Color.White,
                        border = BorderStroke(1.6.dp, hero.primaryColor),
                        modifier = Modifier.fillMaxWidth().aspectRatio(1.1f).clickable {
                            zoomSketchOnly = false
                            showZoomDialog = true
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when {
                                loadingTemplate -> CircularProgressIndicator(color = hero.primaryColor)
                                generatedBitmap != null -> Image(
                                    bitmap = generatedBitmap!!.asImageBitmap(),
                                    contentDescription = "${hero.name} ${selectedVersion.label}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(6.dp)
                                )
                                hero.customSpec != null -> CustomHeroAvatar(spec = hero.customSpec, modifier = Modifier.fillMaxSize().padding(24.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                            ) {
                                Text(
                                    text = "${selectedVersion.label} — ${selectedVersion.description}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    zoomSketchOnly = false
                                    showZoomDialog = true
                                },
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                            ) {
                                Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom template", tint = if (selectedVersion == DrawingVersion.ORIGINAL) Color.White else Color.Black)
                            }
                        }
                    }
                }

                // Extra Action Buttons Row (Color selected template + 3D + Quiz)
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onColorWithVersion(hero, selectedVersion) },
                            colors = ButtonDefaults.buttonColors(containerColor = hero.primaryColor, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.3f).height(50.dp).testTag("detail_color_this_btn")
                        ) {
                            Icon(Icons.Filled.Brush, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("COLOR ${selectedVersion.shortLabel.uppercase()}", style = MaterialTheme.typography.labelSmall)
                        }
                        if (hero.linkedHeroId != null) {
                            OutlinedButton(
                                onClick = { onOpen3DStudio(hero) },
                                border = BorderStroke(1.2.dp, hero.secondaryColor),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(0.9f).height(50.dp)
                            ) {
                                Icon(Icons.Filled.ViewInAr, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("3D", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenQuiz,
                            border = BorderStroke(1.2.dp, RadiantGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RadiantGold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = "Hero quiz", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Full Superhero Information & Abilities Profile
                item {
                    GlowingCard(accentColor = hero.primaryColor) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("HERO PROFILE & ABILITIES", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                if (hero.isEditableSuggested) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = RadiantGold.copy(alpha = 0.22f)) {
                                        Text("Editable Info", style = MaterialTheme.typography.labelSmall, color = RadiantGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                            }
                            InfoRow("Hero Type", hero.heroType)
                            InfoRow("Costume", hero.costumeDesc)
                            InfoRow("Helmet", hero.helmetDesc)
                            InfoRow("Main Colors", hero.mainColorsText)
                            InfoRow("Eyes", hero.eyeColorText)
                            InfoRow("Chest Symbol", hero.chestSymbol)
                            InfoRow("Special Powers", hero.powersText)
                            InfoRow("Abilities", hero.abilitiesText)
                            InfoRow("Strengths", hero.strengthsText)
                            InfoRow("Skills", hero.skillsText)
                            InfoRow("Mission", hero.missionText)
                            InfoRow("Home World", hero.homeWorld)
                            InfoRow("Interesting Facts", hero.factsText)
                        }
                    }
                }

                // Hero's Saved Artwork Gallery
                item {
                    SectionHeader(
                        title = "${hero.name.uppercase()} ARTWORKS",
                        subtitle = if (heroArtworks.isEmpty()) "Save a drawing of ${hero.name} to see it here!" else "${heroArtworks.size} saved drawings",
                        accentColor = hero.primaryColor
                    )
                    if (heroArtworks.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(heroArtworks, key = { it.id }) { art ->
                                Surface(
                                    onClick = { onOpenArtwork(art) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = CosmicSurface,
                                    border = BorderStroke(1.dp, hero.primaryColor),
                                    modifier = Modifier.width(120.dp)
                                ) {
                                    Column {
                                        AsyncImage(
                                            model = File(art.imagePath),
                                            contentDescription = art.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxWidth().height(110.dp).background(Color.White)
                                        )
                                        Text(
                                            art.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            modifier = Modifier.padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }

    // Fullscreen Video Lesson Dialog
    if (fullscreenLesson && hero.lessonVideoRes != null) {
        Dialog(
            onDismissRequest = { fullscreenLesson = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                RawVideoPlayer(
                    videoRes = hero.lessonVideoRes,
                    autoPlay = true,
                    showControls = true,
                    isFullscreen = true,
                    onToggleFullscreen = { fullscreenLesson = false },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    // Zoomable Full-Screen Reference Inspector (Original, Template, or Official Sketch)
    if (showZoomDialog && ((zoomSketchOnly && hero.sketchRes != null) || (!zoomSketchOnly && generatedBitmap != null))) {
        var scale by remember { mutableFloatStateOf(1f) }
        var offset by remember { mutableStateOf(Offset.Zero) }
        val isDarkBg = !zoomSketchOnly && selectedVersion == DrawingVersion.ORIGINAL
        AlertDialog(
            onDismissRequest = { showZoomDialog = false },
            containerColor = if (isDarkBg) Color(0xFF060A18) else Color.White,
            title = {
                Text(
                    if (zoomSketchOnly) "${hero.name} • Pencil Sketch" else "${hero.name} • ${selectedVersion.label}",
                    color = if (isDarkBg) Color.White else Color.Black
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 4f)
                                offset = if (scale <= 1.05f) Offset.Zero else offset + pan
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (zoomSketchOnly && hero.sketchRes != null) {
                        Image(
                            painter = painterResource(hero.sketchRes),
                            contentDescription = "Zoomable hero sketch",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                }
                        )
                    } else if (generatedBitmap != null) {
                        Image(
                            bitmap = generatedBitmap!!.asImageBitmap(),
                            contentDescription = "Zoomable hero reference",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showZoomDialog = false }) { Text("Close") }
            }
        )
    }

    // Owner Edit Profile Dialog
    if (showEditDialog) {
        var name by remember(hero.id) { mutableStateOf(hero.name) }
        var costume by remember(hero.id) { mutableStateOf(hero.costumeDesc) }
        var helmet by remember(hero.id) { mutableStateOf(hero.helmetDesc) }
        var colors by remember(hero.id) { mutableStateOf(hero.mainColorsText) }
        var eyes by remember(hero.id) { mutableStateOf(hero.eyeColorText) }
        var chest by remember(hero.id) { mutableStateOf(hero.chestSymbol) }
        var powers by remember(hero.id) { mutableStateOf(hero.powersText) }
        var abilities by remember(hero.id) { mutableStateOf(hero.abilitiesText) }
        var world by remember(hero.id) { mutableStateOf(hero.homeWorld) }
        var facts by remember(hero.id) { mutableStateOf(hero.factsText) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = CosmicSurface,
            title = { Text("Edit ${hero.name} Info", color = Color.White) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(colors, { colors = it }, label = { Text("Main Costume Colors") }, singleLine = true)
                    OutlinedTextField(eyes, { eyes = it }, label = { Text("Eye Color") }, singleLine = true)
                    OutlinedTextField(chest, { chest = it }, label = { Text("Chest Symbol") }, singleLine = true)
                    OutlinedTextField(world, { world = it }, label = { Text("Home World") }, singleLine = true)
                    OutlinedTextField(helmet, { helmet = it }, label = { Text("Helmet Description") })
                    OutlinedTextField(costume, { costume = it }, label = { Text("Costume Description") })
                    OutlinedTextField(powers, { powers = it }, label = { Text("Special Powers") })
                    OutlinedTextField(abilities, { abilities = it }, label = { Text("Abilities") })
                    OutlinedTextField(facts, { facts = it }, label = { Text("Interesting Facts") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveOverride(
                        HeroOverrideEntity(
                            heroId = hero.id,
                            name = name.trim(),
                            costumeDesc = costume.trim(),
                            helmetDesc = helmet.trim(),
                            mainColorsText = colors.trim(),
                            eyeColorText = eyes.trim(),
                            chestSymbol = chest.trim(),
                            powersText = powers.trim(),
                            abilitiesText = abilities.trim(),
                            homeWorld = world.trim(),
                            factsText = facts.trim(),
                            customImagePath = hero.customImagePath.orEmpty()
                        )
                    )
                    showEditDialog = false
                }) { Text("SAVE PROFILE") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MechaCyan, fontWeight = FontWeight.Bold)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = Color.White)
    }
}
