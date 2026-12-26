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
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HeroCustomizationEntity
import com.example.data.model.CameraView
import com.example.data.model.HeroId
import com.example.data.model.HeroPose
import com.example.data.model.JnspCatalog
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.Hero3DViewer
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CharacterStudioScreen(
    initialHeroId: HeroId,
    startInCustomize: Boolean,
    customizations: Map<String, HeroCustomizationEntity>,
    onSaveCustomization: (HeroCustomizationEntity) -> Unit,
    onRestoreOriginal: (HeroId) -> Unit,
    onDrawHero: (HeroId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedHeroId by remember { mutableStateOf(initialHeroId) }
    var selectedTab by remember { mutableIntStateOf(if (startInCustomize) 1 else 0) }
    var yaw by remember { mutableFloatStateOf(0f) }
    var pitch by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pose by remember { mutableStateOf(HeroPose.STANDING) }

    val hero = JnspCatalog.hero(selectedHeroId)
    val savedCustom = customizations[hero.id.routeKey]
    val activeCustom = savedCustom ?: HeroCustomizationEntity(heroId = hero.id.routeKey)

    val accentOptions = remember {
        listOf(
            0L to Color(0xFF101829),
            Color(0xFF1E90FF).toArgb().toLong() and 0xFFFFFFFFL or 0xFF000000L to Color(0xFF1E90FF),
            Color(0xFFFF2A4B).toArgb().toLong() and 0xFFFFFFFFL or 0xFF000000L to Color(0xFFFF2A4B),
            Color(0xFF00E5FF).toArgb().toLong() and 0xFFFFFFFFL or 0xFF000000L to Color(0xFF00E5FF),
            Color(0xFFA259FF).toArgb().toLong() and 0xFFFFFFFFL or 0xFF000000L to Color(0xFFA259FF),
            Color(0xFFFFC83D).toArgb().toLong() and 0xFFFFFFFFL or 0xFF000000L to Color(0xFFFFC83D),
            Color(0xFF22E58B).toArgb().toLong() and 0xFFFFFFFFL or 0xFF000000L to Color(0xFF22E58B),
            Color(0xFFFF4DA6).toArgb().toLong() and 0xFFFFFFFFL or 0xFF000000L to Color(0xFFFF4DA6)
        )
    }

    CosmicBackdrop(
        accentPrimary = hero.primaryColor,
        accentSecondary = hero.secondaryColor,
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("studio_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("3D CHARACTER STUDIO", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Drag hero to spin 360°", style = MaterialTheme.typography.labelSmall, color = hero.glowColor)
                }
                IconButton(
                    onClick = { onDrawHero(selectedHeroId) },
                    modifier = Modifier.testTag("studio_draw_hero_btn")
                ) {
                    Icon(Icons.Filled.Brush, contentDescription = "Draw ${hero.name}", tint = hero.coreColor)
                }
            }

            // Hero Selector Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(JnspCatalog.heroes) { item ->
                    val selected = item.id == selectedHeroId
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedHeroId = item.id
                            yaw = 0f
                            pitch = 0f
                            zoom = 1f
                        },
                        label = { Text(item.name, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = item.primaryColor.copy(alpha = 0.3f),
                            selectedLabelColor = Color.White
                        ),
                        border = BorderStroke(1.dp, if (selected) item.primaryColor else Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // 3D Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF040814).copy(alpha = 0.72f),
                    border = BorderStroke(1.4.dp, hero.primaryColor.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Hero3DViewer(
                        hero = hero,
                        customization = savedCustom,
                        yawDegrees = yaw,
                        pitchDegrees = pitch,
                        zoom = zoom,
                        pose = pose,
                        onRotateDelta = { dx, dy ->
                            yaw += dx
                            pitch = (pitch + dy).coerceIn(-25f, 25f)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Angle readout badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                ) {
                    Text(
                        text = "${(((yaw % 360f) + 360f) % 360f).toInt()}°  •  ${(zoom * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechaCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Zoom controls
                Column(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { zoom = (zoom + 0.2f).coerceAtMost(2.2f) },
                        modifier = Modifier.testTag("studio_zoom_in")
                    ) {
                        Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom in", tint = Color.White)
                    }
                    IconButton(
                        onClick = { zoom = (zoom - 0.2f).coerceAtLeast(0.75f) },
                        modifier = Modifier.testTag("studio_zoom_out")
                    ) {
                        Icon(Icons.Filled.ZoomOut, contentDescription = "Zoom out", tint = Color.White)
                    }
                }
            }

            // Tabs: 3D View Controls vs Armor Customization
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CosmicSurface.copy(alpha = 0.8f),
                contentColor = hero.glowColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("3D VIEW & POSES", style = MaterialTheme.typography.labelLarge) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("CUSTOMIZE ARMOR", style = MaterialTheme.typography.labelLarge) }
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == 0) {
                    item {
                        Text("Camera Angles", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CameraView.entries) { view ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        yaw = view.yaw
                                        pitch = view.pitch
                                        zoom = view.zoom
                                    },
                                    label = { Text(view.label) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                    item {
                        Text("Hero Poses", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HeroPose.entries.forEach { p ->
                                FilterChip(
                                    selected = pose == p,
                                    onClick = { pose = p },
                                    label = { Text(p.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = hero.primaryColor.copy(alpha = 0.35f),
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                )
                            }
                        }
                    }
                    item {
                        GlowingCard(accentColor = hero.primaryColor) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${hero.name} Identity Blueprint", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text("Helmet: ${hero.helmetDesc}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text("Armor: ${hero.armorDesc}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text("Chest Core: ${hero.chestCoreDesc}", style = MaterialTheme.typography.bodyMedium, color = hero.coreColor)
                            }
                        }
                    }
                } else {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = hero.primaryColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, hero.primaryColor.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Original look is always protected!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { onRestoreOriginal(hero.id) },
                                    modifier = Modifier.height(48.dp).testTag("restore_original_look_btn")
                                ) {
                                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("RESTORE ORIGINAL LOOK", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    item {
                        ColorAccentRow(
                            title = "Armor Color Variation",
                            selectedHex = activeCustom.armorTintHex,
                            options = accentOptions,
                            onSelect = { hex -> onSaveCustomization(activeCustom.copy(armorTintHex = hex)) }
                        )
                    }
                    item {
                        ColorAccentRow(
                            title = "Helmet Color Accent",
                            selectedHex = activeCustom.helmetAccentHex,
                            options = accentOptions,
                            onSelect = { hex -> onSaveCustomization(activeCustom.copy(helmetAccentHex = hex)) }
                        )
                    }
                    item {
                        ColorAccentRow(
                            title = "Shoulder Armor Accent",
                            selectedHex = activeCustom.shoulderAccentHex,
                            options = accentOptions,
                            onSelect = { hex -> onSaveCustomization(activeCustom.copy(shoulderAccentHex = hex)) }
                        )
                    }
                    item {
                        ColorAccentRow(
                            title = "Gloves & Gauntlets",
                            selectedHex = activeCustom.gloveAccentHex,
                            options = accentOptions,
                            onSelect = { hex -> onSaveCustomization(activeCustom.copy(gloveAccentHex = hex)) }
                        )
                    }
                    item {
                        ColorAccentRow(
                            title = "Boots Accent",
                            selectedHex = activeCustom.bootAccentHex,
                            options = accentOptions,
                            onSelect = { hex -> onSaveCustomization(activeCustom.copy(bootAccentHex = hex)) }
                        )
                    }
                    item {
                        Text("Glowing Energy Pattern", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        val patterns = listOf("Classic", "Pulse Lines", "Cosmic", "Lightning")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            patterns.forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = activeCustom.energyPatternIndex == idx,
                                    onClick = { onSaveCustomization(activeCustom.copy(energyPatternIndex = idx)) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                )
                            }
                        }
                    }
                    item {
                        Text("Chest Energy Effect", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        val effects = listOf("Original", "Overcharge", "Rainbow", "Solar Gold")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            effects.forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = activeCustom.coreEffectIndex == idx,
                                    onClick = { onSaveCustomization(activeCustom.copy(coreEffectIndex = idx)) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                )
                            }
                        }
                    }
                    item {
                        Text("Magical Aura Decoration", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        val auras = listOf("Original", "Gold Sparks", "Nebula", "Energy Halo")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            auras.forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = activeCustom.auraEffectIndex == idx,
                                    onClick = { onSaveCustomization(activeCustom.copy(auraEffectIndex = idx)) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { onDrawHero(selectedHeroId) },
                        colors = ButtonDefaults.buttonColors(containerColor = hero.primaryColor, contentColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Filled.Brush, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("DRAW ${hero.name}", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ColorAccentRow(
    title: String,
    selectedHex: Long,
    options: List<Pair<Long, Color>>,
    onSelect: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { (hex, color) ->
                val isSelected = selectedHex == hex
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        } else if (hex == 0L) {
                            Text("OG", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
