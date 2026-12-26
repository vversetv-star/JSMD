package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ArenaTargetKind
import com.example.data.model.FusionEngine
import com.example.data.model.LibraryHero
import com.example.data.model.SavedFusion
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * JNSP HERO POWER FUSION LAB + POWER EXPERIMENT LAB:
 * - Select 2 or 3 heroes to fuse (includes famous named combos + procedural combos for any pair/trio).
 * - Animated cosmic fusion orb sequence and reveal dialog.
 * - Persist fusions to My Fusion Collection, replay animations, or delete.
 * - Test any saved fusion against 6 simulation targets with Energy/Accuracy/Speed/Control/Shield scores.
 */
@Composable
fun FusionLabScreen(
    heroes: List<LibraryHero>,
    savedFusions: List<SavedFusion>,
    animationsEnabled: Boolean,
    reducedMotion: Boolean,
    onSaveFusion: (SavedFusion) -> Unit,
    onDeleteFusion: (String) -> Unit,
    onPlayFusionSound: () -> Unit,
    onPlayTestSound: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val shouldAnimate = animationsEnabled && !reducedMotion
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    val selectedIds = remember { mutableStateListOf<String>() }
    var animatingFusion by remember { mutableStateOf<SavedFusion?>(null) }
    var revealedFusion by remember { mutableStateOf<SavedFusion?>(null) }
    val animProgress = remember { Animatable(0f) }

    // Experiment Lab state
    var activeLabFusion by remember(savedFusions) { mutableStateOf(savedFusions.firstOrNull()) }
    var labTarget by remember { mutableStateOf(ArenaTargetKind.ENERGY_SHIELD) }
    var labBlastText by remember { mutableStateOf("Pick a fusion hero and test its combined powers!") }
    val labPulse = remember { Animatable(0f) }

    fun launchFusionAnimation(fusion: SavedFusion) {
        onPlayFusionSound()
        animatingFusion = fusion
        scope.launch {
            if (shouldAnimate) {
                animProgress.snapTo(0f)
                animProgress.animateTo(1f, tween(1350, easing = LinearEasing))
                delay(180L)
            } else {
                animProgress.snapTo(1f)
            }
            animatingFusion = null
            revealedFusion = fusion
        }
    }

    CosmicBackdrop(
        accentPrimary = NeonPink,
        accentSecondary = ElectricBlue,
        animate = shouldAnimate,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("fusion_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = Color.White)
                }
                Column {
                    Text("HERO POWER FUSION LAB", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text("Combine 2 or 3 Heroes • ${savedFusions.size} Saved Fusions", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CosmicSurface.copy(alpha = 0.88f),
                contentColor = MechaCyan
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("FUSE", style = MaterialTheme.typography.labelLarge) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("MY FUSIONS (${savedFusions.size})", style = MaterialTheme.typography.labelSmall, maxLines = 1) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("LAB TEST", style = MaterialTheme.typography.labelLarge) })
            }

            when (selectedTab) {
                0 -> {
                    val chosenHeroes = heroes.filter { it.id in selectedIds }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Famous Preset Combos
                        item {
                            SectionHeader("LEGENDARY COMBOS", "Tap a preset to auto-select iconic pairs", RadiantGold)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(FusionEngine.namedCombos) { combo ->
                                    val available = combo.key.all { cid -> heroes.any { it.id == cid } }
                                    if (available) {
                                        FilterChip(
                                            selected = selectedIds.toSet() == combo.key,
                                            onClick = {
                                                selectedIds.clear()
                                                selectedIds.addAll(combo.key)
                                            },
                                            label = { Text(combo.name, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.height(48.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Selected Preview Chamber
                        item {
                            GlowingCard(accentColor = if (chosenHeroes.size >= 2) NeonPink else ElectricBlue) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = when {
                                            chosenHeroes.isEmpty() -> "Select 2 or 3 Heroes Below"
                                            chosenHeroes.size == 1 -> "${chosenHeroes[0].name} + Pick 1 or 2 more!"
                                            else -> chosenHeroes.joinToString(" + ") { it.name }
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        chosenHeroes.forEach { h ->
                                            Box(
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(CircleShape)
                                                    .background(h.primaryColor.copy(alpha = 0.25f))
                                            ) {
                                                when {
                                                    !h.customImagePath.isNullOrBlank() && File(h.customImagePath).exists() ->
                                                        AsyncImage(File(h.customImagePath), h.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                                    h.portraitRes != null ->
                                                        JsmdDrawableImage(h.portraitRes, h.name, modifier = Modifier.fillMaxSize())
                                                    h.customSpec != null ->
                                                        CustomHeroAvatar(h.customSpec, modifier = Modifier.fillMaxSize())
                                                }
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            if (chosenHeroes.size in 2..3) {
                                                launchFusionAnimation(FusionEngine.fuse(chosenHeroes))
                                            }
                                        },
                                        enabled = chosenHeroes.size in 2..3,
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonPink, contentColor = Color.White),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("fusion_activate_btn")
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("ACTIVATE FUSION!", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        item {
                            Text("CHOOSE HEROES (${selectedIds.size}/3)", style = MaterialTheme.typography.titleMedium, color = MechaCyan)
                        }

                        items(heroes.chunked(3)) { rowHeroes ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                rowHeroes.forEach { hero ->
                                    val isSel = hero.id in selectedIds
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isSel) hero.primaryColor.copy(alpha = 0.30f) else CosmicSurface,
                                        border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) RadiantGold else hero.primaryColor.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                if (isSel) selectedIds.remove(hero.id)
                                                else if (selectedIds.size < 3) selectedIds.add(hero.id)
                                            }
                                            .testTag("fusion_pick_${hero.id}")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(8.dp)
                                        ) {
                                            Box(modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))) {
                                                when {
                                                    !hero.customImagePath.isNullOrBlank() && File(hero.customImagePath).exists() ->
                                                        AsyncImage(File(hero.customImagePath), hero.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                                    hero.portraitRes != null ->
                                                        JsmdDrawableImage(hero.portraitRes, hero.name, modifier = Modifier.fillMaxSize())
                                                    hero.customSpec != null ->
                                                        CustomHeroAvatar(hero.customSpec, modifier = Modifier.fillMaxSize())
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(hero.name, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                                repeat(3 - rowHeroes.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }

                1 -> {
                    if (savedFusions.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                            GlowingCard(accentColor = NeonPink) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Filled.AutoAwesome, null, tint = RadiantGold, modifier = Modifier.size(56.dp))
                                    Text("No Saved Fusions Yet", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text("Combine 2 or 3 heroes in the Fuse tab and save them to build your Fusion Collection!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
                                    Button(onClick = { selectedTab = 0 }, shape = RoundedCornerShape(14.dp), modifier = Modifier.height(48.dp)) {
                                        Text("CREATE FIRST FUSION")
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
                            items(savedFusions, key = { it.id }) { f ->
                                GlowingCard(accentColor = f.primaryColor) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            FusionOrbBadge(f, sizeDp = 56)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(f.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                                Text(f.parentNames.joinToString(" + "), style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                                                Text(f.emblemTitle, style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                                            }
                                            IconButton(onClick = { onDeleteFusion(f.id) }) {
                                                Icon(Icons.Filled.Delete, "Delete fusion", tint = Color(0xFFFF5A70))
                                            }
                                        }
                                        Text(f.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = { launchFusionAnimation(f) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("REPLAY", style = MaterialTheme.typography.labelSmall)
                                            }
                                            Button(
                                                onClick = {
                                                    activeLabFusion = f
                                                    selectedTab = 2
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = f.primaryColor, contentColor = Color.White),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Icon(Icons.Filled.Science, null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("TEST IN LAB", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val sampleFallback = remember(heroes) {
                        if (heroes.size >= 2) FusionEngine.fuse(heroes.take(2)) else null
                    }
                    val currentFusion = activeLabFusion ?: savedFusions.firstOrNull() ?: sampleFallback
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (savedFusions.isNotEmpty()) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(savedFusions, key = { it.id }) { f ->
                                        FilterChip(
                                            selected = currentFusion?.id == f.id,
                                            onClick = { activeLabFusion = f },
                                            label = { Text(f.name, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.height(48.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (currentFusion != null) {
                            item {
                                val pulse = labPulse.value
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Color(0xFF070C1E),
                                    border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(currentFusion.primaryColor, currentFusion.secondaryColor))),
                                    modifier = Modifier.fillMaxWidth().height(190.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val start = Offset(size.width * 0.22f, size.height * 0.52f)
                                            val end = Offset(size.width * 0.78f, size.height * 0.52f)
                                            drawCircle(currentFusion.primaryColor.copy(alpha = 0.28f), 40.dp.toPx(), start)
                                            drawCircle(Color(labTarget.accentHex).copy(alpha = 0.25f), 42.dp.toPx(), end)
                                            drawCircle(Color(labTarget.accentHex), 32.dp.toPx(), end, style = Stroke(5f))
                                            if (pulse > 0.01f && pulse < 0.99f) {
                                                drawLine(
                                                    brush = Brush.linearGradient(listOf(currentFusion.primaryColor, currentFusion.secondaryColor)),
                                                    start = start,
                                                    end = Offset(start.x + (end.x - start.x) * pulse, end.y),
                                                    strokeWidth = 20f
                                                )
                                                drawCircle(Color.White.copy(alpha = 1f - pulse), 22f + pulse * 70f, end)
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(CosmicSurface.copy(alpha = 0.88f)).padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(currentFusion.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                            Text(labBlastText, style = MaterialTheme.typography.labelSmall, color = MechaCyan, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(ArenaTargetKind.entries) { kind ->
                                        FilterChip(
                                            selected = labTarget == kind,
                                            onClick = { labTarget = kind },
                                            label = { Text(kind.title, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.height(48.dp)
                                        )
                                    }
                                }
                            }
                            item {
                                Button(
                                    onClick = {
                                        onPlayTestSound()
                                        labBlastText = "${currentFusion.powers.random()} hit ${labTarget.title} with ${currentFusion.energyRating}% energy!"
                                        scope.launch {
                                            labPulse.snapTo(0f)
                                            if (shouldAnimate) labPulse.animateTo(1f, tween(650))
                                            else {
                                                labPulse.snapTo(0.6f)
                                                delay(220L)
                                                labPulse.snapTo(1f)
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = currentFusion.primaryColor, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("fusion_lab_test_btn")
                                ) {
                                    Icon(Icons.Filled.Bolt, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("RUN POWER EXPERIMENT", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                            item {
                                GlowingCard(accentColor = currentFusion.secondaryColor) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("EXPERIMENT SCORES", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                        StatBarRow("Energy Rating", currentFusion.energyRating, ElectricBlue)
                                        StatBarRow("Accuracy", currentFusion.accuracy, NeonPink)
                                        StatBarRow("Speed", currentFusion.speed, RadiantGold)
                                        StatBarRow("Control", currentFusion.control, ShadowPurple)
                                        StatBarRow("Shield Performance", currentFusion.shieldPerformance, NeonGreen)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Animated Fusion Sequence Overlay
    animatingFusion?.let { fusing ->
        val p = animProgress.value
        AlertDialog(
            onDismissRequest = {},
            containerColor = Color(0xFF070B1C),
            title = {
                Text("FUSING SUPERHEROES...", style = MaterialTheme.typography.titleLarge, color = RadiantGold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            },
            text = {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val count = fusing.parentIds.size
                        for (i in 0 until count) {
                            val angle = i * (2 * PI / count) + p * PI * 4
                            val dist = (1f - p) * 90.dp.toPx()
                            val pt = Offset(center.x + (cos(angle) * dist).toFloat(), center.y + (sin(angle) * dist).toFloat())
                            drawCircle(if (i == 0) fusing.primaryColor else fusing.secondaryColor, 22.dp.toPx(), pt)
                        }
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color.White, fusing.primaryColor, fusing.secondaryColor.copy(alpha = 0f))),
                            radius = (18.dp.toPx() + p * 72.dp.toPx()),
                            center = center
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }

    // Reveal Dialog
    revealedFusion?.let { f ->
        val alreadySaved = savedFusions.any { it.id == f.id }
        AlertDialog(
            onDismissRequest = { revealedFusion = null },
            containerColor = CosmicSurface,
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    FusionOrbBadge(f, sizeDp = 76)
                    Spacer(Modifier.height(8.dp))
                    Text(f.name, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    Text(f.emblemTitle, style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(f.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("Powers: ${f.powers.take(4).joinToString(" • ")}", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                    StatBarRow("Energy", f.energyRating, ElectricBlue)
                    StatBarRow("Speed", f.speed, RadiantGold)
                    StatBarRow("Shield", f.shieldPerformance, NeonGreen)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveFusion(f)
                        activeLabFusion = f
                        revealedFusion = null
                        selectedTab = 1
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (alreadySaved) NeonGreen else NeonPink, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Save, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (alreadySaved) "SAVED!" else "SAVE FUSION")
                }
            },
            dismissButton = {
                TextButton(onClick = { revealedFusion = null }) { Text("Close", color = TextSecondary) }
            }
        )
    }
}

@Composable
internal fun FusionOrbBadge(fusion: SavedFusion, sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.sweepGradient(listOf(fusion.primaryColor, fusion.secondaryColor, Color.White, fusion.primaryColor))),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF0A1024),
            modifier = Modifier.size((sizeDp - 8).dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = fusion.name, tint = RadiantGold, modifier = Modifier.size((sizeDp / 2).dp))
            }
        }
    }
}
