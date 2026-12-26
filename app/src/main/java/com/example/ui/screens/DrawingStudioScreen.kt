package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixNormal
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BrushTool
import com.example.data.model.CanvasBackground
import com.example.data.model.ExtendedCatalog
import com.example.data.model.ExtendedColorGroup
import com.example.data.model.HeroId
import com.example.data.model.JnspCatalog
import com.example.data.model.PaletteColor
import com.example.data.model.TemplateKind
import com.example.ui.components.StickerIcon
import com.example.ui.components.WorldBackdropArt
import com.example.ui.drawing.DrawingEngine
import com.example.ui.drawing.DrawingVersion
import com.example.ui.drawing.PlacedSticker
import com.example.ui.drawing.TemplateGenerator
import com.example.ui.theme.CosmicBackground
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun DrawingStudioScreen(
    initialHeroId: HeroId,
    initialWorldId: String,
    initialTemplate: TemplateKind,
    initialBackground: CanvasBackground,
    isMagicMode: Boolean,
    activeMissionId: String?,
    editingArtworkId: Long?,
    editingArtworkPath: String?,
    editingArtworkTitle: String?,
    overrideTitle: String? = null,
    overrideHeroKey: String? = null,
    overrideSourceDrawableRes: Int? = null,
    overrideSourceFilePath: String? = null,
    overrideVersion: DrawingVersion = DrawingVersion.COLORING_BW,
    overrideForceOutline: Boolean? = null,
    overrideIsPreMadeOutline: Boolean = false,
    referenceSketchRes: Int? = null,
    startInDrawReferenceMode: Boolean = false,
    initialDrawingSubject: com.example.data.model.DrawingSubject? = null,
    drawingSensitivity: Float = 1.0f,
    onSaveArtwork: (existingId: Long?, title: String, heroKey: String, worldId: String, template: TemplateKind, bg: CanvasBackground, isMagic: Boolean, collection: String, bitmap: Bitmap) -> Unit,
    onExportPng: (title: String, bitmap: Bitmap) -> Unit,
    onSharePng: (title: String, bitmap: Bitmap) -> Unit,
    onCompleteMission: (missionId: String) -> Unit,
    onPlayStrokeSound: () -> Unit,
    onPlayFillSound: () -> Unit = onPlayStrokeSound,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val engine = remember { DrawingEngine() }
    var renderVersion by remember { mutableIntStateOf(0) }
    LaunchedEffect(engine) { engine.onVersionBump = { renderVersion++ } }

    var selectedHeroId by remember { mutableStateOf(initialHeroId) }
    var selectedWorldId by remember { mutableStateOf(initialWorldId) }
    var selectedTemplate by remember { mutableStateOf(initialTemplate) }
    var activeVersion by remember { mutableStateOf(overrideVersion) }
    var usingOverrideSource by remember { mutableStateOf(overrideSourceDrawableRes != null || !overrideSourceFilePath.isNullOrBlank()) }
    var showOutline by remember {
        mutableStateOf(overrideForceOutline ?: (!isMagicMode || activeMissionId != null))
    }
    var bgMode by remember {
        mutableStateOf(
            when {
                overrideForceOutline == true -> CanvasBackground.WHITE
                isMagicMode -> CanvasBackground.DARK_COSMOS
                else -> initialBackground
            }
        )
    }

    var activeTool by remember {
        mutableStateOf(
            when {
                overrideForceOutline == true -> BrushTool.FILL
                isMagicMode -> BrushTool.NEON
                else -> BrushTool.PAINTBRUSH
            }
        )
    }
    var activeColorGroup by remember { mutableStateOf(if (isMagicMode) ExtendedColorGroup.NEON else ExtendedColorGroup.BASIC) }
    var selectedColor by remember {
        mutableStateOf(
            if (isMagicMode) PaletteColor("Neon Blue", Color(0xFF00C2FF))
            else PaletteColor("Blue", Color(0xFF1E78FF))
        )
    }
    var brushSize by remember { mutableFloatStateOf(if (isMagicMode) 18f else 22f) }
    var brushOpacity by remember { mutableFloatStateOf(1f) }

    var panZoomMode by remember { mutableStateOf(false) }
    var canvasScale by remember { mutableFloatStateOf(1f) }
    var canvasOffset by remember { mutableStateOf(Offset.Zero) }
    var viewSize by remember { mutableStateOf(IntSize(1, 1)) }

    var deckTab by remember { mutableIntStateOf(0) }
    val placedStickers = remember { mutableStateListOf<PlacedSticker>() }
    var selectedStickerUid by remember { mutableLongStateOf(-1L) }
    var nextStickerUid by remember { mutableLongStateOf(1L) }

    var showSaveDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showCustomColorDialog by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var activeSubject by remember(initialDrawingSubject) { mutableStateOf(initialDrawingSubject) }
    var activeDifficulty by remember { mutableStateOf(com.example.data.model.DrawingDifficulty.EASY) }
    var showReferencePane by remember(referenceSketchRes, startInDrawReferenceMode) {
        mutableStateOf(startInDrawReferenceMode && referenceSketchRes != null)
    }
    var refSizeExpanded by remember { mutableStateOf(false) }
    var traceOverlayEnabled by remember { mutableStateOf(false) }
    var showRefZoomDialog by remember { mutableStateOf(false) }

    val hero = JnspCatalog.hero(selectedHeroId)
    val activeHeroKey = when {
        activeSubject != null -> "cat_${activeSubject!!.id}_${activeDifficulty.name.lowercase()}"
        usingOverrideSource && !overrideHeroKey.isNullOrBlank() -> overrideHeroKey
        else -> hero.id.routeKey
    }
    val world = JnspCatalog.world(selectedWorldId)
    val mission = activeMissionId?.let { mid -> JnspCatalog.missions.firstOrNull { it.id == mid } }

    var artworkTitle by remember(activeSubject, activeDifficulty) {
        mutableStateOf(
            activeSubject?.let { "${it.name} (${activeDifficulty.label})" }
                ?: editingArtworkTitle
                ?: overrideTitle
                ?: "${hero.name} Art"
        )
    }
    var collectionName by remember { mutableStateOf("My Heroes") }

    // Active transparent outline bitmap used BOTH for display AND for boundary-aware Fill Bucket!
    var activeOutlineBitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(activeSubject, activeDifficulty, usingOverrideSource, overrideSourceDrawableRes, overrideSourceFilePath, selectedHeroId, selectedTemplate, activeVersion) {
        activeOutlineBitmap = if (activeSubject != null) {
            com.example.ui.components.DrawingTemplateRenderer.renderTemplate(
                subject = activeSubject!!,
                difficulty = activeDifficulty
            )
        } else if (usingOverrideSource) {
            if (overrideIsPreMadeOutline || activeVersion == DrawingVersion.ORIGINAL) {
                TemplateGenerator.loadSourceBitmap(context, overrideSourceDrawableRes, overrideSourceFilePath)
            } else {
                TemplateGenerator.renderVersionCached(
                    context,
                    cacheKey = "ov_${activeHeroKey}_${overrideSourceDrawableRes ?: overrideSourceFilePath?.hashCode() ?: 0}",
                    drawableRes = overrideSourceDrawableRes,
                    filePath = overrideSourceFilePath,
                    version = activeVersion,
                    transparentBg = (activeVersion != DrawingVersion.SKETCH)
                )
            }
        } else {
            val res = DrawingEngine.outlineResForTemplate(hero, selectedTemplate)
            BitmapFactory.decodeResource(context.resources, res)
        }
    }

    LaunchedEffect(editingArtworkPath) {
        if (!editingArtworkPath.isNullOrBlank()) {
            engine.loadSavedFile(editingArtworkPath)
        }
    }

    fun toBitmapOffset(pointer: Offset): Offset {
        val sx = engine.width.toFloat() / viewSize.width.coerceAtLeast(1)
        val sy = engine.height.toFloat() / viewSize.height.coerceAtLeast(1)
        return Offset(
            (pointer.x * sx).coerceIn(0f, engine.width - 1f),
            (pointer.y * sy).coerceIn(0f, engine.height - 1f)
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicBackground)
    ) {
        // Top Action Bar
        Surface(
            color = CosmicSurface,
            border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("draw_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Column {
                        Text(
                            text = when {
                                usingOverrideSource && !overrideTitle.isNullOrBlank() -> overrideTitle
                                isMagicMode -> "MAGIC ART STUDIO"
                                else -> hero.name
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = mission?.title ?: "${activeVersion.shortLabel} • ${selectedTemplate.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = hero.glowColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val canUndoNow = remember(renderVersion) { engine.canUndo }
                    val canRedoNow = remember(renderVersion) { engine.canRedo }
                    IconButton(onClick = { engine.undo() }, enabled = canUndoNow, modifier = Modifier.testTag("draw_undo_btn")) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", tint = if (canUndoNow) Color.White else Color.White.copy(alpha = 0.3f))
                    }
                    IconButton(onClick = { engine.redo() }, enabled = canRedoNow, modifier = Modifier.testTag("draw_redo_btn")) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo", tint = if (canRedoNow) Color.White else Color.White.copy(alpha = 0.3f))
                    }
                    IconButton(onClick = { showClearDialog = true }, modifier = Modifier.testTag("draw_clear_btn")) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear canvas", tint = Color.White)
                    }
                    IconButton(onClick = { showSaveDialog = true }, modifier = Modifier.testTag("draw_save_btn")) {
                        Icon(Icons.Filled.Save, contentDescription = stringResource(R.string.cd_save_artwork), tint = MechaCyan)
                    }
                }
            }
        }

        // Secondary Action Strip: Zoom In / Zoom Out / Reset View / Outline / Export / Share / Mission Finish
        LazyRow(
            modifier = Modifier.fillMaxWidth().background(CosmicBackground).padding(vertical = 4.dp),
            contentPadding = PaddingValues(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                FilterChip(
                    selected = activeSubject != null,
                    onClick = { showCategoryPicker = true },
                    leadingIcon = { Icon(Icons.Filled.Layers, null, modifier = Modifier.size(16.dp)) },
                    label = { Text(activeSubject?.let { "${it.name} (${activeDifficulty.label})" } ?: "Categories", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp).testTag("draw_categories_btn")
                )
            }
            if (referenceSketchRes != null) {
                item {
                    FilterChip(
                        selected = showReferencePane,
                        onClick = { showReferencePane = !showReferencePane },
                        leadingIcon = { Icon(Icons.Filled.Draw, null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Ref Sketch", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(48.dp).testTag("draw_ref_sketch_toggle")
                    )
                }
            }
            item {
                FilterChip(
                    selected = showOutline,
                    onClick = { showOutline = !showOutline },
                    leadingIcon = { Icon(if (showOutline) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Outline", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp).testTag("draw_outline_toggle")
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = { canvasScale = (canvasScale + 0.35f).coerceAtMost(3.5f) },
                    leadingIcon = { Icon(Icons.Filled.ZoomIn, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Zoom+", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp)
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = {
                        canvasScale = (canvasScale - 0.35f).coerceAtLeast(1f)
                        if (canvasScale <= 1.01f) canvasOffset = Offset.Zero
                    },
                    leadingIcon = { Icon(Icons.Filled.ZoomOut, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Zoom-", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp)
                )
            }
            item {
                FilterChip(
                    selected = panZoomMode,
                    onClick = { panZoomMode = !panZoomMode },
                    leadingIcon = { Icon(Icons.Filled.OpenWith, null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (panZoomMode) "Pan ${(canvasScale * 100).toInt()}%" else "Move", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp).testTag("draw_panzoom_toggle")
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = { canvasScale = 1f; canvasOffset = Offset.Zero; panZoomMode = false },
                    leadingIcon = { Icon(Icons.Filled.RestartAlt, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Reset", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp)
                )
            }
            items(JnspCatalog.heroes) { h ->
                val selected = activeSubject == null && !usingOverrideSource && h.id == selectedHeroId
                FilterChip(
                    selected = selected,
                    onClick = { activeSubject = null; usingOverrideSource = false; selectedHeroId = h.id },
                    label = { Text(h.name.split(" ").first(), style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = h.primaryColor.copy(alpha = 0.32f), selectedLabelColor = Color.White),
                    border = BorderStroke(1.dp, if (selected) h.primaryColor else CosmicBorder),
                    modifier = Modifier.height(48.dp)
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = {
                        val bmp = engine.buildCompositeBitmap(
                            context, hero, selectedTemplate, showOutline, bgMode, world.themeColor, placedStickers, activeOutlineBitmap
                        )
                        onExportPng(artworkTitle, bmp)
                    },
                    leadingIcon = { Icon(Icons.Filled.Download, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("PNG", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp).testTag("draw_export_btn")
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = {
                        val bmp = engine.buildCompositeBitmap(
                            context, hero, selectedTemplate, showOutline, bgMode, world.themeColor, placedStickers, activeOutlineBitmap
                        )
                        onSharePng(artworkTitle, bmp)
                    },
                    leadingIcon = { Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Share", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp).testTag("draw_share_btn")
                )
            }
            if (mission != null) {
                item {
                    Button(
                        onClick = {
                            val bmp = engine.buildCompositeBitmap(
                                context, hero, selectedTemplate, showOutline, bgMode, world.themeColor, placedStickers, activeOutlineBitmap
                            )
                            onSaveArtwork(editingArtworkId, mission.title, activeHeroKey, selectedWorldId, selectedTemplate, bgMode, isMagicMode, "Missions", bmp)
                            onCompleteMission(mission.id)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color(0xFF042614)),
                        modifier = Modifier.height(48.dp).testTag("mission_complete_btn")
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("FINISH (+${mission.starsReward}★)", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Optional Split-Screen Pencil Sketch Reference Panel (Mode B: Draw the Superhero)
        if (showReferencePane && referenceSketchRes != null) {
            val refWeight = if (refSizeExpanded) 0.85f else 0.45f
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, MechaCyan),
                modifier = Modifier
                    .weight(refWeight)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(referenceSketchRes),
                        contentDescription = "Pencil sketch drawing reference",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .clickable { showRefZoomDialog = true }
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CosmicSurface.copy(alpha = 0.88f),
                        modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                    ) {
                        Text(
                            "DRAW REFERENCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MechaCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.align(Alignment.TopEnd).padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = traceOverlayEnabled,
                            onClick = { traceOverlayEnabled = !traceOverlayEnabled },
                            label = { Text("Trace", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(48.dp).testTag("draw_trace_toggle")
                        )
                        IconButton(onClick = { refSizeExpanded = !refSizeExpanded }) {
                            Icon(
                                if (refSizeExpanded) Icons.Filled.UnfoldLess else Icons.Filled.UnfoldMore,
                                contentDescription = "Resize sketch reference",
                                tint = Color(0xFF0F172A)
                            )
                        }
                        IconButton(onClick = { showRefZoomDialog = true }) {
                            Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom sketch reference", tint = Color(0xFF0F172A))
                        }
                        IconButton(onClick = { showReferencePane = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Hide sketch reference", tint = Color(0xFF334155))
                        }
                    }
                }
            }
        }

        // MAIN DRAWING & COLORING CANVAS
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, hero.primaryColor.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                .background(Color(0xFF0B1020)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = canvasScale
                        scaleY = canvasScale
                        translationX = canvasOffset.x
                        translationY = canvasOffset.y
                    }
                    .onSizeChanged { viewSize = it }
                    .then(
                        if (panZoomMode) {
                            Modifier.pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    canvasScale = (canvasScale * zoom).coerceIn(1f, 3.5f)
                                    canvasOffset = if (canvasScale <= 1.01f) Offset.Zero else Offset(
                                        (canvasOffset.x + pan.x).coerceIn(-600f, 600f),
                                        (canvasOffset.y + pan.y).coerceIn(-600f, 600f)
                                    )
                                }
                            }
                        } else {
                            Modifier
                                .pointerInput(activeTool, selectedColor, bgMode, brushSize, brushOpacity, activeOutlineBitmap, showOutline) {
                                    detectTapGestures { offset ->
                                        val bp = toBitmapOffset(offset)
                                        when (activeTool) {
                                            BrushTool.FILL -> {
                                                engine.floodFill(
                                                    bp.x, bp.y, selectedColor,
                                                    outlineMask = if (showOutline) activeOutlineBitmap else null,
                                                    opacity = brushOpacity
                                                )
                                                onPlayFillSound()
                                            }
                                            BrushTool.EYEDROPPER -> {
                                                val sampled = engine.sampleColor(bp.x, bp.y, bgMode)
                                                selectedColor = PaletteColor("Picked", sampled)
                                                activeTool = BrushTool.PAINTBRUSH
                                                onPlayStrokeSound()
                                            }
                                            BrushTool.STICKER -> Unit
                                            else -> {
                                                engine.pushUndoSnapshot()
                                                engine.strokeSegment(bp, bp, activeTool, selectedColor, brushSize * drawingSensitivity, brushOpacity)
                                                onPlayStrokeSound()
                                            }
                                        }
                                    }
                                }
                                .pointerInput(activeTool, selectedColor, brushSize, brushOpacity, drawingSensitivity) {
                                    detectDragGestures(
                                        onDragStart = { start ->
                                            if (activeTool != BrushTool.FILL && activeTool != BrushTool.EYEDROPPER && activeTool != BrushTool.STICKER) {
                                                engine.pushUndoSnapshot()
                                                val bp = toBitmapOffset(start)
                                                engine.strokeSegment(bp, bp, activeTool, selectedColor, brushSize * drawingSensitivity, brushOpacity)
                                                onPlayStrokeSound()
                                            }
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            if (activeTool != BrushTool.FILL && activeTool != BrushTool.EYEDROPPER && activeTool != BrushTool.STICKER) {
                                                val prev = toBitmapOffset(change.previousPosition)
                                                val cur = toBitmapOffset(change.position)
                                                engine.strokeSegment(prev, cur, activeTool, selectedColor, brushSize * drawingSensitivity, brushOpacity)
                                            }
                                        }
                                    )
                                }
                        }
                    )
            ) {
                when (bgMode) {
                    CanvasBackground.WHITE -> Box(Modifier.fillMaxSize().background(Color.White))
                    CanvasBackground.DARK_COSMOS -> Box(
                        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF040714), Color(0xFF0E1838), Color(0xFF1A1038))))
                    )
                    CanvasBackground.WORLD_SCENE -> WorldBackdropArt(world = world, dimAlpha = 0.15f, modifier = Modifier.fillMaxSize())
                    CanvasBackground.TRANSPARENT -> {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cell = 24.dp.toPx()
                            val cols = (size.width / cell).toInt() + 1
                            val rows = (size.height / cell).toInt() + 1
                            for (r in 0 until rows) {
                                for (c in 0 until cols) {
                                    drawRect(
                                        color = if ((r + c) % 2 == 0) Color(0xFFE6EBF5) else Color(0xFFC5CEE0),
                                        topLeft = Offset(c * cell, r * cell),
                                        size = Size(cell, cell)
                                    )
                                }
                            }
                        }
                    }
                }

                // Optional faint Trace Guide behind paint strokes for kids practicing Draw Mode
                if (traceOverlayEnabled && referenceSketchRes != null) {
                    Image(
                        painter = painterResource(referenceSketchRes),
                        contentDescription = "Tracing guide",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().alpha(0.24f)
                    )
                }

                // Live user paint layer (underneath black outlines!)
                val displayBitmap = remember(renderVersion) { engine.paintBitmap }
                Image(
                    bitmap = displayBitmap.asImageBitmap(),
                    contentDescription = "Superhero drawing canvas",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                // Black outline overlay kept visible ABOVE colors!
                if (showOutline && activeOutlineBitmap != null) {
                    val isDimReference = activeVersion == DrawingVersion.ORIGINAL && !overrideIsPreMadeOutline
                    val tint = if (isDimReference) null
                    else if (bgMode == CanvasBackground.DARK_COSMOS) ColorFilter.tint(hero.glowColor.copy(alpha = 0.85f))
                    else null
                    Image(
                        bitmap = activeOutlineBitmap!!.asImageBitmap(),
                        contentDescription = "Coloring page outline",
                        contentScale = ContentScale.FillBounds,
                        colorFilter = tint,
                        modifier = Modifier.fillMaxSize().alpha(if (isDimReference) 0.42f else 0.94f)
                    )
                }

                // Interactive Stickers
                placedStickers.forEach { sticker ->
                    val isSelected = sticker.uid == selectedStickerUid
                    val sx = (sticker.normX * viewSize.width - 36f).roundToInt()
                    val sy = (sticker.normY * viewSize.height - 36f).roundToInt()
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(sx, sy) }
                            .graphicsLayer { scaleX = sticker.scale; scaleY = sticker.scale; rotationZ = sticker.rotation }
                            .pointerInput(sticker.uid) { detectTapGestures { selectedStickerUid = sticker.uid } }
                            .pointerInput(sticker.uid, viewSize) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val idx = placedStickers.indexOfFirst { it.uid == sticker.uid }
                                    if (idx >= 0) {
                                        val s = placedStickers[idx]
                                        placedStickers[idx] = s.copy(
                                            normX = (s.normX + dragAmount.x / viewSize.width.coerceAtLeast(1)).coerceIn(0.08f, 0.92f),
                                            normY = (s.normY + dragAmount.y / viewSize.height.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                                        )
                                        selectedStickerUid = s.uid
                                    }
                                }
                            }
                            .then(if (isSelected) Modifier.border(2.dp, RadiantGold, RoundedCornerShape(12.dp)) else Modifier)
                            .padding(4.dp)
                    ) {
                        StickerIcon(sticker = sticker.asset, size = 64.dp)
                    }
                }
            }

            // Selected sticker controls
            val activeSticker = placedStickers.firstOrNull { it.uid == selectedStickerUid }
            if (activeSticker != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CosmicSurface.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, RadiantGold),
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                        IconButton(onClick = {
                            val idx = placedStickers.indexOfFirst { it.uid == activeSticker.uid }
                            if (idx >= 0) placedStickers[idx] = activeSticker.copy(scale = (activeSticker.scale - 0.18f).coerceAtLeast(0.5f))
                        }) { Icon(Icons.Filled.ZoomOut, "Shrink", tint = Color.White) }
                        IconButton(onClick = {
                            val idx = placedStickers.indexOfFirst { it.uid == activeSticker.uid }
                            if (idx >= 0) placedStickers[idx] = activeSticker.copy(scale = (activeSticker.scale + 0.18f).coerceAtMost(2.5f))
                        }) { Icon(Icons.Filled.ZoomIn, "Grow", tint = Color.White) }
                        IconButton(onClick = {
                            val idx = placedStickers.indexOfFirst { it.uid == activeSticker.uid }
                            if (idx >= 0) placedStickers[idx] = activeSticker.copy(rotation = (activeSticker.rotation + 20f) % 360f)
                        }) { Icon(Icons.Filled.RotateRight, "Rotate", tint = Color.White) }
                        IconButton(onClick = {
                            engine.stampSticker(activeSticker)
                            placedStickers.removeAll { it.uid == activeSticker.uid }
                            selectedStickerUid = -1L
                        }) { Icon(Icons.Filled.CheckCircle, "Stamp", tint = NeonGreen) }
                        IconButton(onClick = {
                            placedStickers.removeAll { it.uid == activeSticker.uid }
                            selectedStickerUid = -1L
                        }) { Icon(Icons.Filled.Close, "Remove", tint = Color(0xFFFF5A70)) }
                    }
                }
            }
        }

        // Bottom Studio Deck
        Surface(
            color = CosmicSurface,
            border = BorderStroke(1.dp, CosmicBorder),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val tabs = listOf("TOOLS", "COLORS", "POSES", "STICKERS", "SIZE")
                    tabs.forEachIndexed { idx, label ->
                        val selected = deckTab == idx
                        Surface(
                            onClick = { deckTab = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) hero.primaryColor.copy(alpha = 0.28f) else Color.Transparent,
                            border = if (selected) BorderStroke(1.dp, hero.primaryColor) else null,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else TextSecondary, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }

                when (deckTab) {
                    0 -> LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        items(BrushTool.entries) { tool ->
                            val selected = activeTool == tool
                            Surface(
                                onClick = {
                                    activeTool = tool; panZoomMode = false
                                    if (tool == BrushTool.STICKER) deckTab = 3
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) (if (tool.isMagic) Color(0xFF8B1D7B) else hero.primaryColor.copy(alpha = 0.35f)) else CosmicSurfaceElevated,
                                border = BorderStroke(1.2.dp, if (selected) MechaCyan else CosmicBorder),
                                modifier = Modifier.width(64.dp).height(62.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(4.dp)) {
                                    Icon(toolIcon(tool), tool.label, tint = if (selected) Color.White else if (tool.isMagic) Color(0xFFFF79C6) else TextSecondary, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.height(3.dp))
                                    Text(tool.label, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else TextSecondary, maxLines = 1)
                                }
                            }
                        }
                    }
                    1 -> {
                        LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ExtendedColorGroup.entries) { grp ->
                                FilterChip(
                                    selected = activeColorGroup == grp,
                                    onClick = { activeColorGroup = grp },
                                    label = { Text(grp.label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        val swatches = ExtendedCatalog.extendedColorPalettes[activeColorGroup].orEmpty()
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            item {
                                Surface(
                                    onClick = { showCustomColorDialog = true },
                                    shape = CircleShape,
                                    color = CosmicSurfaceElevated,
                                    border = BorderStroke(1.5.dp, RadiantGold),
                                    modifier = Modifier.size(48.dp).testTag("custom_color_picker_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Add, contentDescription = "Custom color picker", tint = RadiantGold, modifier = Modifier.size(22.dp))
                                    }
                                }
                            }
                            items(swatches) { swatch ->
                                val selected = selectedColor.name == swatch.name
                                Box(
                                    modifier = Modifier.size(48.dp).clip(CircleShape).clickable {
                                        selectedColor = swatch
                                        if (activeTool == BrushTool.ERASER || activeTool == BrushTool.STICKER) activeTool = BrushTool.PAINTBRUSH
                                    },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (selected) 40.dp else 34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (swatch.secondaryColor != null) Brush.linearGradient(listOf(swatch.color, swatch.secondaryColor))
                                                else Brush.linearGradient(listOf(swatch.color, swatch.color))
                                            )
                                            .border(if (selected) 2.5.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.35f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (swatch.isGlitter) Icon(Icons.Filled.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                    2 -> LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        items(TemplateKind.entries) { tpl ->
                            val selected = !usingOverrideSource && selectedTemplate == tpl
                            Surface(
                                onClick = { usingOverrideSource = false; selectedTemplate = tpl; showOutline = true },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) hero.primaryColor.copy(alpha = 0.3f) else CosmicSurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) hero.glowColor else CosmicBorder),
                                modifier = Modifier.width(106.dp).height(62.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.Center) {
                                    Text(tpl.label, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
                                    Text(tpl.subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    3 -> LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        items(JnspCatalog.stickers) { sticker ->
                            Surface(
                                onClick = {
                                    val uid = nextStickerUid++
                                    placedStickers.add(PlacedSticker(uid = uid, asset = sticker))
                                    selectedStickerUid = uid; panZoomMode = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = CosmicSurfaceElevated,
                                border = BorderStroke(1.dp, sticker.primaryColor.copy(alpha = 0.6f)),
                                modifier = Modifier.width(72.dp).height(64.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(4.dp)) {
                                    StickerIcon(sticker = sticker, size = 34.dp)
                                    Text(sticker.label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
                                }
                            }
                        }
                    }
                    4 -> Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Size", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.width(42.dp))
                            Slider(value = brushSize, onValueChange = { brushSize = it }, valueRange = 4f..64f, colors = SliderDefaults.colors(thumbColor = MechaCyan, activeTrackColor = ElectricBlue), modifier = Modifier.weight(1f))
                            Text("${brushSize.toInt()}px", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.width(38.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Alpha", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.width(42.dp))
                            Slider(value = brushOpacity, onValueChange = { brushOpacity = it }, valueRange = 0.15f..1f, colors = SliderDefaults.colors(thumbColor = RadiantGold, activeTrackColor = RadiantGold), modifier = Modifier.weight(1f))
                            Text("${(brushOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.width(38.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CanvasBackground.entries.forEach { bg ->
                                FilterChip(selected = bgMode == bg, onClick = { bgMode = bg }, label = { Text(bg.label, style = MaterialTheme.typography.labelSmall) }, modifier = Modifier.weight(1f).height(48.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomColorDialog) {
        var hue by remember { mutableFloatStateOf(200f) }
        var sat by remember { mutableFloatStateOf(0.9f) }
        var valB by remember { mutableFloatStateOf(1f) }
        val previewColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, valB)))
        AlertDialog(
            onDismissRequest = { showCustomColorDialog = false },
            containerColor = CosmicSurface,
            title = { Text("Create Custom Color", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(14.dp)).background(previewColor).border(2.dp, Color.White, RoundedCornerShape(14.dp)))
                    Text("Hue", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
                    Text("Saturation", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Slider(value = sat, onValueChange = { sat = it }, valueRange = 0f..1f)
                    Text("Brightness", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Slider(value = valB, onValueChange = { valB = it }, valueRange = 0.1f..1f)
                }
            },
            confirmButton = {
                Button(onClick = {
                    selectedColor = PaletteColor("Custom", previewColor)
                    showCustomColorDialog = false
                }) { Text("USE COLOR") }
            },
            dismissButton = { TextButton(onClick = { showCustomColorDialog = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = CosmicSurface,
            title = { Text("Save Artwork", style = MaterialTheme.typography.titleLarge, color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = artworkTitle, onValueChange = { artworkTitle = it }, label = { Text("Artwork Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = collectionName, onValueChange = { collectionName = it }, label = { Text("Collection") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val bmp = engine.buildCompositeBitmap(
                            context, hero, selectedTemplate, showOutline, bgMode, world.themeColor, placedStickers, activeOutlineBitmap
                        )
                        onSaveArtwork(editingArtworkId, artworkTitle, activeHeroKey, selectedWorldId, selectedTemplate, bgMode, isMagicMode, collectionName, bmp)
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("save_confirm_btn")
                ) { Text("SAVE") }
            },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = CosmicSurface,
            title = { Text("Clear Canvas?", style = MaterialTheme.typography.titleLarge, color = Color.White) },
            text = { Text("This clears your paint strokes. You can still tap Undo right after!", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        engine.clearCanvas()
                        placedStickers.clear()
                        selectedStickerUid = -1L
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2A4B))
                ) { Text("CLEAR") }
            },
            dismissButton = { TextButton(onClick = { showClearDialog = false }) { Text("Keep Drawing", color = TextPrimary) } }
        )
    }

    if (showRefZoomDialog && referenceSketchRes != null) {
        var rScale by remember { mutableFloatStateOf(1f) }
        var rOffset by remember { mutableStateOf(Offset.Zero) }
        AlertDialog(
            onDismissRequest = { showRefZoomDialog = false },
            containerColor = Color.White,
            title = { Text("Pencil Sketch Reference", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                rScale = (rScale * zoom).coerceIn(1f, 4f)
                                rOffset = if (rScale <= 1.05f) Offset.Zero else rOffset + pan
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(referenceSketchRes),
                        contentDescription = "Zoomable sketch reference",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = rScale
                                scaleY = rScale
                                translationX = rOffset.x
                                translationY = rOffset.y
                            }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRefZoomDialog = false }) { Text("Close") }
            }
        )
    }

    if (showCategoryPicker) {
        var pickedCategory by remember {
            mutableStateOf(activeSubject?.category ?: com.example.data.model.DrawingCategory.ANIMALS)
        }
        val subjects = remember(pickedCategory) {
            com.example.data.model.UniverseCatalog.drawingSubjects.filter { it.category == pickedCategory }
        }
        AlertDialog(
            onDismissRequest = { showCategoryPicker = false },
            containerColor = CosmicSurface,
            title = { Text("Drawing Categories & Levels", color = MechaCyan, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Difficulty selector
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        com.example.data.model.DrawingDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = activeDifficulty == diff,
                                onClick = { activeDifficulty = diff },
                                label = { Text(diff.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            )
                        }
                    }
                    // Category selector row
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(com.example.data.model.DrawingCategory.entries) { cat ->
                            FilterChip(
                                selected = pickedCategory == cat,
                                onClick = {
                                    if (cat == com.example.data.model.DrawingCategory.SUPERHEROES) {
                                        activeSubject = null
                                        showOutline = true
                                        showCategoryPicker = false
                                    } else {
                                        pickedCategory = cat
                                    }
                                },
                                label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                    // Subjects in category
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        subjects.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { subj ->
                                    Button(
                                        onClick = {
                                            activeSubject = subj
                                            usingOverrideSource = false
                                            showOutline = true
                                            bgMode = CanvasBackground.WHITE
                                            showCategoryPicker = false
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (activeSubject?.id == subj.id) ElectricBlue else CosmicSurfaceElevated,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text(subj.name, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryPicker = false }) { Text("Close", color = Color.White) }
            }
        )
    }
}

private fun toolIcon(tool: BrushTool): ImageVector = when (tool) {
    BrushTool.PENCIL -> Icons.Filled.Create
    BrushTool.PAINTBRUSH -> Icons.Filled.Brush
    BrushTool.FINE_MARKER -> Icons.Filled.Gesture
    BrushTool.THICK_MARKER -> Icons.Filled.Layers
    BrushTool.CRAYON -> Icons.Filled.Palette
    BrushTool.WATERCOLOR -> Icons.Filled.WaterDrop
    BrushTool.SPRAY -> Icons.Filled.Grain
    BrushTool.GLOW -> Icons.Filled.Star
    BrushTool.NEON -> Icons.Filled.AutoAwesome
    BrushTool.MAGIC -> Icons.Filled.AutoAwesome
    BrushTool.ERASER -> Icons.Filled.AutoFixNormal
    BrushTool.FILL -> Icons.Filled.FormatColorFill
    BrushTool.EYEDROPPER -> Icons.Filled.Colorize
    BrushTool.STICKER -> Icons.Filled.Star
}
