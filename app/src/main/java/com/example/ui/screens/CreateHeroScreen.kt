package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CustomHeroEntity
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CreateHeroScreen(
    onSaveHero: (CustomHeroEntity) -> Unit,
    onDrawBlankHero: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var name by remember { mutableStateOf("") }
    var powers by remember { mutableStateOf("") }
    var abilities by remember { mutableStateOf("") }
    var homeWorld by remember { mutableStateOf("Blue Galaxy World") }
    var helmetStyle by remember { mutableIntStateOf(0) }
    var armorStyle by remember { mutableIntStateOf(0) }
    var chestEmblem by remember { mutableIntStateOf(0) }
    var energyEffect by remember { mutableIntStateOf(0) }
    var hasCape by remember { mutableStateOf(false) }

    val colorChoices = remember {
        listOf(
            Color(0xFF1E90FF), Color(0xFFFF2A4B), Color(0xFF00E5FF),
            Color(0xFFA259FF), Color(0xFF10B981), Color(0xFFFFC83D),
            Color(0xFFFF4DA6), Color(0xFFF97316), Color(0xFF1E293B), Color(0xFFE2E8F0)
        )
    }
    var primaryColor by remember { mutableStateOf(colorChoices[0]) }
    var secondaryColor by remember { mutableStateOf(colorChoices[2]) }
    var eyeColor by remember { mutableStateOf(colorChoices[2]) }

    val previewSpec = CustomHeroEntity(
        id = "preview",
        name = name.ifBlank { "New Hero" },
        helmetStyle = helmetStyle,
        armorStyle = armorStyle,
        primaryColorHex = (primaryColor.toArgb().toLong() and 0xFFFFFFFFL),
        secondaryColorHex = (secondaryColor.toArgb().toLong() and 0xFFFFFFFFL),
        eyeColorHex = (eyeColor.toArgb().toLong() and 0xFFFFFFFFL),
        chestEmblemIndex = chestEmblem,
        energyEffectIndex = energyEffect,
        hasCape = hasCape,
        powersText = powers,
        abilitiesText = abilities,
        homeWorld = homeWorld
    )

    CosmicBackdrop(
        accentPrimary = primaryColor,
        accentSecondary = secondaryColor,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("create_hero_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Text("CREATE YOUR OWN HERO", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }

            // Live Interactive Preview
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CosmicSurface.copy(alpha = 0.85f),
                border = BorderStroke(1.5.dp, primaryColor),
                modifier = Modifier.fillMaxWidth().height(210.dp).padding(horizontal = 16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CustomHeroAvatar(spec = previewSpec, modifier = Modifier.size(190.dp))
                    Text(
                        text = name.ifBlank { "Your Hero Preview" },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Superhero Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    BuilderOptionRow("Helmet Style", listOf("Classic", "Winged", "Visor", "Crown"), helmetStyle) { helmetStyle = it }
                }
                item {
                    BuilderOptionRow("Armor Style", listOf("Sleek", "Heavy", "Stealth", "Royal"), armorStyle) { armorStyle = it }
                }
                item {
                    BuilderOptionRow("Chest Emblem", listOf("Circle", "Triangle", "Hex", "Bolt", "Star"), chestEmblem) { chestEmblem = it }
                }
                item {
                    BuilderOptionRow("Energy Effect", listOf("None", "Aura", "Sparks", "Glow"), energyEffect) { energyEffect = it }
                }
                item {
                    BuilderColorRow("Main Costume Color", colorChoices, primaryColor) { primaryColor = it }
                }
                item {
                    BuilderColorRow("Accent / Trim Color", colorChoices, secondaryColor) { secondaryColor = it }
                }
                item {
                    BuilderColorRow("Glowing Eye Color", colorChoices, eyeColor) { eyeColor = it }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Add Superhero Cape", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Switch(checked = hasCape, onCheckedChange = { hasCape = it })
                    }
                }
                item {
                    OutlinedTextField(powers, { powers = it }, label = { Text("Powers (e.g. Lightning, Flight)") }, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(abilities, { abilities = it }, label = { Text("Abilities & Mission") }, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(homeWorld, { homeWorld = it }, label = { Text("Home World") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val entity = previewSpec.copy(
                                    id = "custom_${System.currentTimeMillis()}",
                                    name = name.trim().ifEmpty { "My Custom Hero" },
                                    costumeDesc = "Original hero created inside JSMD Hero Builder.",
                                    createdAt = System.currentTimeMillis()
                                )
                                onSaveHero(entity)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color(0xFF042614)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("save_custom_hero_btn")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("SAVE HERO", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onDrawBlankHero,
                            border = BorderStroke(1.2.dp, MechaCyan),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Icon(Icons.Filled.Brush, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("BLANK CANVAS", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun BuilderOptionRow(
    title: String,
    labels: List<String>,
    selectedIdx: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(labels.size) { idx ->
                FilterChip(
                    selected = selectedIdx == idx,
                    onClick = { onSelect(idx) },
                    label = { Text(labels[idx]) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }
    }
}

@Composable
private fun BuilderColorRow(
    title: String,
    colors: List<Color>,
    selected: Color,
    onSelect: (Color) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(colors) { c ->
                val isSel = c == selected
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).clickable { onSelect(c) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(c),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSel) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CustomHeroAvatar(
    spec: CustomHeroEntity,
    modifier: Modifier = Modifier
) {
    val primary = Color(spec.primaryColorHex)
    val secondary = Color(spec.secondaryColorHex)
    val eyeColor = Color(spec.eyeColorHex)

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val h = size.height
        val w = size.width

        // Energy Aura
        if (spec.energyEffectIndex > 0) {
            drawCircle(
                brush = Brush.radialGradient(listOf(secondary.copy(alpha = 0.42f), Color.Transparent), Offset(cx, h * 0.45f), w * 0.48f),
                radius = w * 0.48f,
                center = Offset(cx, h * 0.45f)
            )
            if (spec.energyEffectIndex == 2) {
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    drawCircle(secondary, 4f, Offset(cx + (cos(a) * w * 0.36f).toFloat(), h * 0.45f + (sin(a) * h * 0.32f).toFloat()))
                }
            }
        }

        // Cape
        if (spec.hasCape) {
            val cape = Path().apply {
                moveTo(cx - w * 0.16f, h * 0.32f)
                lineTo(cx - w * 0.36f, h * 0.88f)
                lineTo(cx + w * 0.36f, h * 0.88f)
                lineTo(cx + w * 0.16f, h * 0.32f)
                close()
            }
            drawPath(cape, secondary.copy(alpha = 0.78f))
            drawPath(cape, Color.White.copy(alpha = 0.35f), style = Stroke(2f))
        }

        // Shoulders & Torso
        val shoulderSpan = if (spec.armorStyle == 1) w * 0.27f else w * 0.21f
        val torso = Path().apply {
            moveTo(cx - shoulderSpan, h * 0.34f)
            lineTo(cx + shoulderSpan, h * 0.34f)
            lineTo(cx + w * 0.14f, h * 0.66f)
            lineTo(cx - w * 0.14f, h * 0.66f)
            close()
        }
        drawPath(torso, primary)
        drawPath(torso, secondary, style = Stroke(3.5f))

        // Arms & Gloves
        drawRoundRect(primary, Offset(cx - shoulderSpan - w * 0.08f, h * 0.36f), Size(w * 0.08f, h * 0.30f))
        drawRoundRect(primary, Offset(cx + shoulderSpan, h * 0.36f), Size(w * 0.08f, h * 0.30f))
        drawRoundRect(secondary, Offset(cx - shoulderSpan - w * 0.08f, h * 0.56f), Size(w * 0.08f, h * 0.10f))
        drawRoundRect(secondary, Offset(cx + shoulderSpan, h * 0.56f), Size(w * 0.08f, h * 0.10f))

        // Legs & Boots
        drawRoundRect(primary, Offset(cx - w * 0.13f, h * 0.66f), Size(w * 0.10f, h * 0.24f))
        drawRoundRect(primary, Offset(cx + w * 0.03f, h * 0.66f), Size(w * 0.10f, h * 0.24f))
        drawRoundRect(secondary, Offset(cx - w * 0.13f, h * 0.80f), Size(w * 0.10f, h * 0.10f))
        drawRoundRect(secondary, Offset(cx + w * 0.03f, h * 0.80f), Size(w * 0.10f, h * 0.10f))

        // Helmet
        val headY = h * 0.21f
        val headR = w * 0.11f
        drawCircle(primary, headR, Offset(cx, headY))
        drawCircle(secondary, headR, Offset(cx, headY), style = Stroke(3f))
        if (spec.helmetStyle == 1) { // Winged
            drawLine(secondary, Offset(cx - headR, headY - 4f), Offset(cx - headR * 1.45f, headY - headR * 1.15f), 5f)
            drawLine(secondary, Offset(cx + headR, headY - 4f), Offset(cx + headR * 1.45f, headY - headR * 1.15f), 5f)
        } else if (spec.helmetStyle == 3) { // Crown
            val crown = Path().apply {
                moveTo(cx - headR * 0.8f, headY - headR * 0.6f)
                lineTo(cx, headY - headR * 1.65f)
                lineTo(cx + headR * 0.8f, headY - headR * 0.6f)
            }
            drawPath(crown, secondary, style = Stroke(4f))
        }
        // Glowing Eyes
        if (spec.helmetStyle == 2) {
            drawRect(eyeColor, Offset(cx - headR * 0.65f, headY - 4f), Size(headR * 1.3f, 8f))
        } else {
            drawCircle(eyeColor, headR * 0.18f, Offset(cx - headR * 0.36f, headY - 2f))
            drawCircle(eyeColor, headR * 0.18f, Offset(cx + headR * 0.36f, headY - 2f))
        }

        // Chest Emblem
        val cy = h * 0.46f
        val er = w * 0.065f
        when (spec.chestEmblemIndex) {
            0 -> drawCircle(secondary, er, Offset(cx, cy))
            1 -> {
                val p = Path().apply { moveTo(cx - er, cy - er * 0.7f); lineTo(cx + er, cy - er * 0.7f); lineTo(cx, cy + er); close() }
                drawPath(p, secondary)
            }
            2 -> {
                val hex = Path().apply {
                    for (i in 0 until 6) {
                        val a = i * PI / 3.0
                        val px = cx + (cos(a) * er).toFloat()
                        val py = cy + (sin(a) * er).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(hex, secondary)
            }
            3 -> {
                val bolt = Path().apply {
                    moveTo(cx + er * 0.3f, cy - er); lineTo(cx - er * 0.5f, cy); lineTo(cx, cy)
                    lineTo(cx - er * 0.3f, cy + er); lineTo(cx + er * 0.5f, cy); lineTo(cx, cy); close()
                }
                drawPath(bolt, eyeColor)
            }
            else -> drawCircle(eyeColor, er, Offset(cx, cy), style = Stroke(4f))
        }
    }
}
