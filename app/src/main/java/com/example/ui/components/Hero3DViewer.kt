package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.HeroCustomizationEntity
import com.example.data.model.CoreShape
import com.example.data.model.HeroPose
import com.example.data.model.HeroProfile
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive 3D Superhero Studio viewport.
 * Supports 360-degree touch rotation (yaw/pitch), zoom, pose switching, animated idle hover,
 * holographic turntable pedestal, live armor customization overlays, and displays the
 * original JNSP reference artwork faithfully from front/angled views while rendering a
 * true perspective-projected 3D armored back/side silhouette when rotated past 90 degrees.
 */
@Composable
fun Hero3DViewer(
    hero: HeroProfile,
    customization: HeroCustomizationEntity?,
    yawDegrees: Float,
    pitchDegrees: Float,
    zoom: Float,
    pose: HeroPose,
    onRotateDelta: (dx: Float, dy: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "hero_3d_idle")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse"
    )
    val hoverY = sin(pulse) * when (pose) {
        HeroPose.FLYING -> 18f
        HeroPose.POWER -> 10f
        else -> 6f
    }
    val glowPulse = 0.65f + 0.35f * ((sin(pulse * 1.5f) + 1f) / 2f)

    val normYaw = ((yawDegrees % 360f) + 540f) % 360f - 180f
    val showingBack = abs(normYaw) > 95f
    val armorTint = customization?.armorTintHex?.takeIf { it != 0L }?.let { Color(it) }
    val helmetAccent = customization?.helmetAccentHex?.takeIf { it != 0L }?.let { Color(it) } ?: hero.primaryColor
    val shoulderAccent = customization?.shoulderAccentHex?.takeIf { it != 0L }?.let { Color(it) } ?: hero.primaryColor
    val gloveAccent = customization?.gloveAccentHex?.takeIf { it != 0L }?.let { Color(it) } ?: hero.secondaryColor
    val bootAccent = customization?.bootAccentHex?.takeIf { it != 0L }?.let { Color(it) } ?: hero.primaryColor
    val coreColor = when (customization?.coreEffectIndex ?: 0) {
        1 -> Color(0xFFFFFFFF)
        2 -> Color(0xFFFF4DA6)
        3 -> Color(0xFFFFC83D)
        else -> hero.coreColor
    }
    val auraColor = when (customization?.auraEffectIndex ?: 0) {
        1 -> Color(0xFFFFC83D)
        2 -> Color(0xFFFF4DA6)
        3 -> hero.secondaryColor
        else -> hero.glowColor
    }
    val patternIdx = customization?.energyPatternIndex ?: 0

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onRotateDelta(dragAmount.x * 0.7f, -dragAmount.y * 0.35f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Rotating holographic pedestal & energy aura
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.80f
            val ringW = size.width * 0.68f * zoom.coerceIn(0.8f, 1.3f)
            val ringH = ringW * 0.24f

            // Ambient radial hero glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor.copy(alpha = 0.32f * glowPulse), Color.Transparent),
                    center = Offset(cx, size.height * 0.45f),
                    radius = size.minDimension * 0.56f
                ),
                radius = size.minDimension * 0.56f,
                center = Offset(cx, size.height * 0.45f)
            )

            // Rotating holographic base rings
            for (i in 0..2) {
                val scale = 1f - i * 0.18f
                drawOval(
                    color = hero.primaryColor.copy(alpha = 0.35f + i * 0.2f),
                    topLeft = Offset(cx - ringW * scale / 2f, cy - ringH * scale / 2f + i * 8f),
                    size = Size(ringW * scale, ringH * scale),
                    style = Stroke(width = if (i == 0) 3.5f else 2.5f)
                )
            }
            // Orbiting energy nodes around turntable
            for (n in 0 until 6) {
                val angle = pulse + n * (PI / 3.0) + (yawDegrees * PI / 180.0)
                val ox = cx + cos(angle).toFloat() * (ringW * 0.5f)
                val oy = cy + sin(angle).toFloat() * (ringH * 0.5f)
                drawCircle(
                    color = coreColor.copy(alpha = 0.85f),
                    radius = 5.dp.toPx(),
                    center = Offset(ox, oy)
                )
            }

            // Extra aura particles/wings based on customization
            if ((customization?.auraEffectIndex ?: 0) >= 1) {
                for (p in 0 until 12) {
                    val a = pulse * 1.2f + p * (PI / 6.0)
                    val px = cx + cos(a).toFloat() * (size.minDimension * 0.36f)
                    val py = size.height * 0.42f + sin(a * 1.3f).toFloat() * (size.minDimension * 0.30f)
                    drawCircle(auraColor.copy(alpha = 0.65f * glowPulse), 3.5.dp.toPx(), Offset(px, py))
                }
            }
        }

        // Main 3D-rotated superhero figure
        Box(
            modifier = Modifier
                .offset { IntOffset(0, hoverY.roundToInt()) }
                .size(265.dp)
                .graphicsLayer {
                    cameraDistance = 14f * density
                    rotationY = if (showingBack) normYaw - 180f else normYaw
                    rotationX = pitchDegrees.coerceIn(-25f, 25f) + when (pose) {
                        HeroPose.FLYING -> 12f
                        HeroPose.BATTLE -> -4f
                        else -> 0f
                    }
                    rotationZ = when (pose) {
                        HeroPose.FLYING -> -8f
                        HeroPose.BATTLE -> 5f
                        else -> 0f
                    }
                    scaleX = zoom.coerceIn(0.75f, 2.2f)
                    scaleY = zoom.coerceIn(0.75f, 2.2f)
                },
            contentAlignment = Alignment.Center
        ) {
            if (!showingBack) {
                // Depth rim shadow plate (creates solid 3D slab parallax when rotated)
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .graphicsLayer {
                            translationX = -sin(normYaw * PI / 180.0).toFloat() * 14f
                        }
                        .clip(RoundedCornerShape(28.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            color = hero.primaryColor.copy(alpha = 0.42f),
                            size = size,
                            style = Stroke(width = 6f)
                        )
                    }
                }

                // Original JNSP reference superhero portrait preserved identically
                JsmdDrawableImage(
                    resId = hero.portraitRes,
                    contentDescription = "${hero.name} 3D view",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(230.dp)
                        .clip(RoundedCornerShape(26.dp))
                )

                // Optional non-destructive custom armor tint layer
                if (armorTint != null) {
                    Canvas(
                        modifier = Modifier
                            .size(230.dp)
                            .clip(RoundedCornerShape(26.dp))
                    ) {
                        drawRect(color = armorTint.copy(alpha = 0.24f))
                    }
                }

                // Interactive glowing armor accent & core energy overlay
                Canvas(
                    modifier = Modifier
                        .size(230.dp)
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    val cx = size.width / 2f
                    val coreY = size.height * 0.46f
                    val coreR = size.minDimension * (0.09f + if (pose == HeroPose.POWER) 0.03f * glowPulse else 0.01f * glowPulse)

                    // Outer crisp 3D frame glow
                    drawRect(
                        brush = Brush.linearGradient(listOf(helmetAccent, coreColor, shoulderAccent)),
                        size = size,
                        style = Stroke(width = 5f)
                    )

                    // Chest energy core highlight matching hero's exact emblem geometry
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(coreColor.copy(alpha = 0.55f * glowPulse), Color.Transparent),
                            Offset(cx, coreY),
                            coreR * 2.5f
                        ),
                        radius = coreR * 2.5f,
                        center = Offset(cx, coreY)
                    )
                    when (hero.coreShape) {
                        CoreShape.CIRCLE -> drawCircle(
                            color = coreColor.copy(alpha = 0.72f * glowPulse),
                            radius = coreR * 0.9f,
                            center = Offset(cx, coreY),
                            style = Stroke(width = 3f)
                        )
                        CoreShape.TRIANGLE -> {
                            val tri = Path().apply {
                                moveTo(cx - coreR, coreY - coreR * 0.65f)
                                lineTo(cx + coreR, coreY - coreR * 0.65f)
                                lineTo(cx, coreY + coreR * 0.95f)
                                close()
                            }
                            drawPath(tri, coreColor.copy(alpha = 0.78f * glowPulse), style = Stroke(3.5f))
                        }
                        CoreShape.HEXAGON -> {
                            val hex = Path().apply {
                                for (i in 0 until 6) {
                                    val a = i * PI / 3.0
                                    val px = cx + (cos(a) * coreR).toFloat()
                                    val py = coreY + (sin(a) * coreR).toFloat()
                                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                                }
                                close()
                            }
                            drawPath(hex, coreColor.copy(alpha = 0.8f * glowPulse), style = Stroke(3.5f))
                        }
                        CoreShape.V_EMBLEM -> {
                            val vPath = Path().apply {
                                moveTo(cx - coreR * 1.15f, coreY - coreR * 0.5f)
                                lineTo(cx, coreY + coreR * 0.8f)
                                lineTo(cx + coreR * 1.15f, coreY - coreR * 0.5f)
                            }
                            drawPath(vPath, coreColor.copy(alpha = 0.85f * glowPulse), style = Stroke(4f))
                        }
                    }

                    // Energy pattern lines when customized
                    if (patternIdx > 0) {
                        val lineAlpha = 0.48f * glowPulse
                        val pColor = if (patternIdx == 2) Color(0xFFFF4DA6) else coreColor
                        for (k in 0..3) {
                            val offset = 16f + k * 14f
                            drawLine(
                                pColor.copy(alpha = lineAlpha),
                                Offset(offset, size.height * 0.25f),
                                Offset(offset + 28f, size.height * 0.78f),
                                strokeWidth = 2.5f
                            )
                            drawLine(
                                pColor.copy(alpha = lineAlpha),
                                Offset(size.width - offset, size.height * 0.25f),
                                Offset(size.width - offset - 28f, size.height * 0.78f),
                                strokeWidth = 2.5f
                            )
                        }
                    }

                    // Subtle corner markers for customized shoulders, gloves, boots
                    if (customization != null) {
                        drawCircle(shoulderAccent.copy(alpha = 0.8f), 7f, Offset(size.width * 0.24f, size.height * 0.33f))
                        drawCircle(shoulderAccent.copy(alpha = 0.8f), 7f, Offset(size.width * 0.76f, size.height * 0.33f))
                        drawCircle(gloveAccent.copy(alpha = 0.8f), 7f, Offset(size.width * 0.16f, size.height * 0.68f))
                        drawCircle(gloveAccent.copy(alpha = 0.8f), 7f, Offset(size.width * 0.84f, size.height * 0.68f))
                        drawCircle(bootAccent.copy(alpha = 0.8f), 7f, Offset(size.width * 0.35f, size.height * 0.92f))
                        drawCircle(bootAccent.copy(alpha = 0.8f), 7f, Offset(size.width * 0.65f, size.height * 0.92f))
                    }
                }
            } else {
                // Rear armored 3D blueprint view showing back armor plates, spine core & thruster pack
                Canvas(modifier = Modifier.size(230.dp)) {
                    val cx = size.width / 2f
                    val plateBase = armorTint ?: hero.baseArmorColor
                    // Back torso silhouette
                    val backTorso = Path().apply {
                        moveTo(cx - 32f, 24f)
                        lineTo(cx + 32f, 24f)
                        lineTo(cx + 42f, 58f)
                        lineTo(cx + 76f, 76f)
                        lineTo(cx + 66f, 165f)
                        lineTo(cx + 46f, 206f)
                        lineTo(cx - 46f, 206f)
                        lineTo(cx - 66f, 165f)
                        lineTo(cx - 76f, 76f)
                        lineTo(cx - 42f, 58f)
                        close()
                    }
                    drawPath(backTorso, Brush.verticalGradient(listOf(plateBase.copy(alpha = 0.98f), Color(0xFF0A0E1B))))
                    drawPath(backTorso, hero.primaryColor.copy(alpha = 0.85f), style = Stroke(width = 4f))

                    // Helmet back crest
                    drawRoundRect(
                        color = helmetAccent.copy(alpha = 0.5f),
                        topLeft = Offset(cx - 10f, 18f),
                        size = Size(20f, 44f),
                        style = Stroke(width = 3f)
                    )
                    // Shoulder armor thrusters
                    drawCircle(shoulderAccent.copy(alpha = 0.7f * glowPulse), 16f, Offset(cx - 56f, 92f), style = Stroke(4f))
                    drawCircle(shoulderAccent.copy(alpha = 0.7f * glowPulse), 16f, Offset(cx + 56f, 92f), style = Stroke(4f))

                    // Glowing spinal power conduit
                    for (seg in 0 until 5) {
                        val sy = 78f + seg * 22f
                        drawRoundRect(
                            color = coreColor.copy(alpha = (0.65f + 0.35f * glowPulse)),
                            topLeft = Offset(cx - 12f, sy),
                            size = Size(24f, 12f)
                        )
                    }
                    // Rear power core vent
                    drawCircle(
                        Brush.radialGradient(listOf(coreColor, hero.primaryColor, Color.Transparent), Offset(cx, 122f), 42f),
                        radius = 42f,
                        center = Offset(cx, 122f)
                    )
                    drawCircle(Color.White.copy(alpha = 0.8f), 11f, Offset(cx, 122f))
                }
            }
        }
    }
}
