package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ArenaTargetKind
import com.example.data.model.HeroPower
import com.example.data.model.LibraryHero
import com.example.data.model.PowerEffectStyle
import com.example.data.model.UniverseCatalog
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
 * JNSP SUPERPOWER ARENA:
 * Safe, kid-friendly fictional superpower simulation stage featuring all 22 heroes,
 * 6 tailored powers per hero, 6 interactive training targets, animated Canvas energy FX,
 * sound effects, and a live Power Statistics Dashboard.
 */
@Composable
fun SuperpowerArenaScreen(
    heroes: List<LibraryHero>,
    animationsEnabled: Boolean,
    reducedMotion: Boolean,
    arenaTestsCount: Int,
    onPowerTested: () -> Unit,
    onPlayPowerSound: () -> Unit,
    onPlayHitSound: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val shouldAnimate = animationsEnabled && !reducedMotion
    val scope = rememberCoroutineScope()

    var selectedHeroId by remember { mutableStateOf(heroes.firstOrNull()?.id ?: "blue_master") }
    val hero = remember(heroes, selectedHeroId) {
        heroes.firstOrNull { it.id == selectedHeroId } ?: heroes.first()
    }
    val powers = remember(hero) { UniverseCatalog.powersForHero(hero) }
    val stats = remember(hero) { UniverseCatalog.statsForHero(hero) }

    var selectedTarget by remember { mutableStateOf(ArenaTargetKind.TRAINING_ROBOT) }
    var activePower by remember { mutableStateOf<HeroPower?>(null) }
    var targetIntegrity by remember(selectedTarget) { mutableIntStateOf(selectedTarget.maxIntegrity) }
    var energyCharge by remember { mutableIntStateOf(100) }
    var comboHits by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("Tap any superpower below to test it safely on the ${selectedTarget.title}!") }

    val effectProgress = remember { Animatable(0f) }

    // Recharge energy smoothly
    LaunchedEffect(Unit) {
        while (true) {
            delay(900L)
            if (energyCharge < 100) {
                energyCharge = (energyCharge + 8).coerceAtMost(100)
            }
        }
    }

    val driftPhase = if (shouldAnimate && selectedTarget == ArenaTargetKind.MOVING_TARGET) {
        val inf = rememberInfiniteTransition(label = "arena_drift")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
            label = "drift"
        )
        v
    } else 0f

    fun triggerPower(power: HeroPower) {
        activePower = power
        onPlayPowerSound()
        onPowerTested()
        energyCharge = (energyCharge - power.energyCost).coerceAtLeast(15)
        val dmg = (power.powerRating / 4).coerceIn(14, 30)
        val nextIntegrity = (targetIntegrity - dmg)
        targetIntegrity = if (nextIntegrity <= 0) {
            comboHits++
            statusText = "${power.name} overloaded the ${selectedTarget.title}! Simulator reset for your next test."
            selectedTarget.maxIntegrity
        } else {
            comboHits++
            statusText = "${power.name}: ${power.description} (+$dmg sim charge)"
            nextIntegrity
        }
        scope.launch {
            effectProgress.snapTo(0f)
            if (shouldAnimate) {
                delay(180L)
                onPlayHitSound()
                effectProgress.animateTo(1f, animationSpec = tween(720, easing = FastOutSlowInEasing))
            } else {
                onPlayHitSound()
                effectProgress.snapTo(0.65f)
                delay(280L)
                effectProgress.snapTo(1f)
            }
        }
    }

    CosmicBackdrop(
        accentPrimary = hero.primaryColor,
        accentSecondary = hero.secondaryColor,
        animate = shouldAnimate,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("arena_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Column {
                        Text("SUPERPOWER ARENA", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        Text("Safe Simulator • $arenaTestsCount Tests Logged", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                    }
                }
                IconButton(
                    onClick = {
                        targetIntegrity = selectedTarget.maxIntegrity
                        energyCharge = 100
                        statusText = "Simulator refreshed!"
                    },
                    modifier = Modifier.testTag("arena_reset_btn")
                ) {
                    Icon(Icons.Filled.Refresh, "Reset target", tint = RadiantGold)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Selector
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(heroes, key = { it.id }) { h ->
                            val selected = h.id == hero.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) h.primaryColor.copy(alpha = 0.28f) else CosmicSurface,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) h.primaryColor else CosmicBorder),
                                modifier = Modifier
                                    .width(84.dp)
                                    .clickable {
                                        selectedHeroId = h.id
                                        activePower = null
                                        statusText = "${h.name} entered the Arena! Choose a power."
                                    }
                                    .testTag("arena_hero_${h.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp))) {
                                        when {
                                            !h.customImagePath.isNullOrBlank() && File(h.customImagePath).exists() ->
                                                AsyncImage(File(h.customImagePath), h.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                            h.portraitRes != null ->
                                                JsmdDrawableImage(h.portraitRes, h.name, modifier = Modifier.fillMaxSize())
                                            h.customSpec != null ->
                                                CustomHeroAvatar(h.customSpec, modifier = Modifier.fillMaxSize())
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        h.name.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Interactive Arena Stage
                item {
                    val t = effectProgress.value
                    val targetColor = Color(selectedTarget.accentHex)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF060B1A),
                        border = BorderStroke(1.6.dp, Brush.horizontalGradient(listOf(hero.primaryColor, targetColor))),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(225.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Animated FX Layer
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val heroPos = Offset(size.width * 0.20f, size.height * 0.56f)
                                val driftY = sin(driftPhase) * size.height * 0.16f
                                val targetPos = Offset(size.width * 0.78f, size.height * 0.54f + driftY)

                                // Arena grid lines
                                val gridColor = ElectricBlue.copy(alpha = 0.12f)
                                for (i in 1..4) {
                                    val y = size.height * (0.58f + i * 0.09f)
                                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1.5f)
                                }
                                drawCircle(
                                    color = targetColor.copy(alpha = 0.22f),
                                    radius = 52.dp.toPx(),
                                    center = targetPos
                                )
                                drawCircle(
                                    color = targetColor,
                                    radius = 40.dp.toPx(),
                                    center = targetPos,
                                    style = Stroke(width = 4.dp.toPx())
                                )
                                drawCircle(
                                    color = targetColor.copy(alpha = 0.75f),
                                    radius = 22.dp.toPx(),
                                    center = targetPos,
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                                drawCircle(color = targetColor, radius = 9.dp.toPx(), center = targetPos)

                                // Active superpower FX
                                val p = activePower
                                if (p != null && t < 0.99f) {
                                    val alpha = (1f - t * 0.65f).coerceIn(0f, 1f)
                                    when (p.effectStyle) {
                                        PowerEffectStyle.ENERGY_BLAST -> {
                                            val end = Offset(
                                                heroPos.x + (targetPos.x - heroPos.x) * (t * 1.4f).coerceAtMost(1f),
                                                heroPos.y + (targetPos.y - heroPos.y) * (t * 1.4f).coerceAtMost(1f)
                                            )
                                            drawLine(hero.primaryColor.copy(alpha = alpha), heroPos, end, strokeWidth = 22f)
                                            drawLine(Color.White.copy(alpha = alpha), heroPos, end, strokeWidth = 7f)
                                            if (t > 0.45f) {
                                                drawCircle(hero.secondaryColor.copy(alpha = alpha), radius = (45f + t * 90f), center = targetPos)
                                            }
                                        }
                                        PowerEffectStyle.SHIELD_DOME -> {
                                            drawCircle(
                                                color = hero.primaryColor.copy(alpha = alpha * 0.35f),
                                                radius = (34.dp.toPx() + t * 44.dp.toPx()),
                                                center = heroPos
                                            )
                                            drawCircle(
                                                color = MechaCyan.copy(alpha = alpha),
                                                radius = (34.dp.toPx() + t * 44.dp.toPx()),
                                                center = heroPos,
                                                style = Stroke(width = 6f)
                                            )
                                        }
                                        PowerEffectStyle.SPEED_BOLTS -> {
                                            for (i in 0..4) {
                                                val yOff = (i - 2) * 18f
                                                val startX = heroPos.x + t * size.width * 0.35f
                                                drawLine(
                                                    color = hero.secondaryColor.copy(alpha = alpha),
                                                    start = Offset((startX - 90f).coerceAtLeast(heroPos.x), heroPos.y + yOff),
                                                    end = Offset((startX + 120f).coerceAtMost(targetPos.x), heroPos.y + yOff),
                                                    strokeWidth = 6f
                                                )
                                            }
                                        }
                                        PowerEffectStyle.ENERGY_WAVE -> {
                                            for (ring in 0..2) {
                                                val rt = (t - ring * 0.14f).coerceIn(0f, 1f)
                                                if (rt > 0f) {
                                                    drawCircle(
                                                        color = hero.primaryColor.copy(alpha = (1f - rt) * 0.9f),
                                                        radius = rt * size.width * 0.72f,
                                                        center = heroPos,
                                                        style = Stroke(width = 8f)
                                                    )
                                                }
                                            }
                                        }
                                        PowerEffectStyle.POWER_JUMP -> {
                                            val arcX = heroPos.x + (targetPos.x - heroPos.x) * t
                                            val arcY = heroPos.y - sin(t * PI).toFloat() * 115.dp.toPx()
                                            drawCircle(hero.primaryColor.copy(alpha = alpha * 0.55f), radius = 34f, center = Offset(arcX, arcY))
                                            drawCircle(Color.White.copy(alpha = alpha), radius = 14f, center = Offset(arcX, arcY))
                                        }
                                        PowerEffectStyle.COSMIC_NOVA -> {
                                            for (i in 0..11) {
                                                val ang = i * (2 * PI / 12) + t * 2.2
                                                val dist = 30f + t * 240f
                                                val pt = Offset(
                                                    heroPos.x + (cos(ang) * dist).toFloat(),
                                                    heroPos.y + (sin(ang) * dist).toFloat()
                                                )
                                                drawLine(
                                                    color = if (i % 2 == 0) hero.primaryColor.copy(alpha = alpha) else RadiantGold.copy(alpha = alpha),
                                                    start = heroPos,
                                                    end = pt,
                                                    strokeWidth = 8f
                                                )
                                            }
                                            drawCircle(Color.White.copy(alpha = alpha * 0.7f), radius = 24f + t * 48f, center = heroPos)
                                        }
                                    }
                                }
                            }

                            // Hero avatar positioned on left
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 18.dp, top = 16.dp)
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(hero.primaryColor.copy(alpha = 0.16f))
                            ) {
                                when {
                                    !hero.customImagePath.isNullOrBlank() && File(hero.customImagePath).exists() ->
                                        AsyncImage(File(hero.customImagePath), hero.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    hero.portraitRes != null ->
                                        JsmdDrawableImage(hero.portraitRes, hero.name, modifier = Modifier.fillMaxSize())
                                    hero.customSpec != null ->
                                        CustomHeroAvatar(hero.customSpec, modifier = Modifier.fillMaxSize())
                                }
                            }

                            // Top stage HUD
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(99.dp), color = CosmicSurface.copy(alpha = 0.85f)) {
                                    Text(
                                        "ENERGY $energyCharge%  •  HITS $comboHits",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MechaCyan,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(shape = RoundedCornerShape(99.dp), color = CosmicSurface.copy(alpha = 0.85f)) {
                                    Text(
                                        "TARGET $targetIntegrity/${selectedTarget.maxIntegrity}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = targetColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Bottom explanation strip
                            Surface(
                                color = CosmicSurface.copy(alpha = 0.88f),
                                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            ) {
                                Text(
                                    statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Target Selector (6 Safe Simulation Targets)
                item {
                    SectionHeader("SIMULATION TARGETS", "Choose a safe futuristic training simulator", MechaCyan)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ArenaTargetKind.entries) { kind ->
                            val selected = selectedTarget == kind
                            val col = Color(kind.accentHex)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedTarget = kind
                                    statusText = "${kind.title} deployed: ${kind.subtitle}"
                                },
                                label = { Text(kind.title, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = col.copy(alpha = 0.28f),
                                    selectedLabelColor = Color.White
                                ),
                                border = BorderStroke(1.dp, if (selected) col else CosmicBorder),
                                modifier = Modifier.height(48.dp).testTag("arena_target_${kind.name.lowercase()}")
                            )
                        }
                    }
                }

                // Power Control Panel (6 hero-specific powers)
                item {
                    SectionHeader("${hero.name.uppercase()} POWERS", "Tap to launch animated effects & sound", hero.primaryColor)
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        powers.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { power ->
                                    val icon = when (power.effectStyle) {
                                        PowerEffectStyle.ENERGY_BLAST -> Icons.Filled.Bolt
                                        PowerEffectStyle.SHIELD_DOME -> Icons.Filled.Shield
                                        PowerEffectStyle.SPEED_BOLTS -> Icons.Filled.Speed
                                        PowerEffectStyle.ENERGY_WAVE -> Icons.Filled.Waves
                                        PowerEffectStyle.POWER_JUMP -> Icons.Filled.AutoAwesome
                                        PowerEffectStyle.COSMIC_NOVA -> Icons.Filled.AutoAwesome
                                    }
                                    val isCurrent = activePower?.id == power.id
                                    Button(
                                        onClick = { triggerPower(power) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isCurrent) hero.primaryColor else CosmicSurfaceElevated,
                                            contentColor = Color.White
                                        ),
                                        border = BorderStroke(1.2.dp, hero.primaryColor.copy(alpha = if (isCurrent) 1f else 0.6f)),
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(58.dp)
                                            .testTag("arena_power_${power.id}")
                                    ) {
                                        Icon(icon, null, tint = if (isCurrent) Color.White else MechaCyan, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(power.name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("PWR ${power.powerRating}", style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Power Statistics Dashboard
                item {
                    GlowingCard(accentColor = hero.primaryColor) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("POWER STATISTICS DASHBOARD", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            StatBarRow("Energy Level", stats.energyLevel, ElectricBlue)
                            StatBarRow("Animation Strength", stats.animationStrength, MechaCyan)
                            StatBarRow("Speed", stats.speed, RadiantGold)
                            StatBarRow("Shield Effect", stats.shieldEffect, NeonGreen)
                            StatBarRow("Accuracy", stats.accuracy, Color(0xFFFF4DA6))
                            StatBarRow("Special Effect", stats.specialEffect, ShadowPurple)
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
internal fun StatBarRow(label: String, value: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text("$value / 100", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = color,
            trackColor = Color.White.copy(alpha = 0.12f),
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
        )
    }
}
