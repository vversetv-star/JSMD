package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import com.example.data.model.DrawingWorld
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders the visual backdrop for any of the 10 JNSP drawing worlds.
 * Worlds 1-4 display the real cropped JNSP universe artwork; Worlds 5-10 render
 * vibrant stylized cosmic/elemental environments.
 */
@Composable
fun WorldBackdropArt(
    world: DrawingWorld,
    modifier: Modifier = Modifier,
    dimAlpha: Float = 0.25f
) {
    Box(modifier = modifier) {
        if (world.backdropRes != null) {
            JsmdDrawableImage(
                resId = world.backdropRes,
                contentDescription = "${world.name} scenery",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = dimAlpha),
                            world.themeColor.copy(alpha = 0.22f),
                            Color(0xFF060A18).copy(alpha = 0.78f)
                        )
                    )
                )
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize().alpha(1f)) {
                val w = size.width
                val h = size.height
                drawRect(
                    Brush.verticalGradient(
                        listOf(
                            world.themeColor.copy(alpha = 0.45f),
                            world.accentColor.copy(alpha = 0.30f),
                            Color(0xFF080E22)
                        )
                    )
                )
                when (world.id) {
                    "rainbow_art" -> {
                        val colors = listOf(
                            Color(0xFFFF2A4B), Color(0xFFFF8C00), Color(0xFFFFE042),
                            Color(0xFF22E58B), Color(0xFF1E90FF), Color(0xFFA259FF)
                        )
                        colors.forEachIndexed { i, c ->
                            drawArc(
                                color = c.copy(alpha = 0.55f),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(w * -0.15f + i * 16f, h * 0.22f + i * 16f),
                                size = Size(w * 1.3f - i * 32f, h * 1.1f),
                                style = Stroke(width = 16f)
                            )
                        }
                        for (i in 0..8) {
                            drawCircle(
                                Color.White.copy(alpha = 0.32f),
                                radius = 26f + (i % 3) * 14f,
                                center = Offset(w * (i / 8f), h * 0.85f)
                            )
                        }
                    }
                    "magic_water" -> {
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0077B6), Color(0xFF00B4D8), Color(0xFF03045E))
                            )
                        )
                        for (i in 0..5) {
                            val y = h * (0.35f + i * 0.11f)
                            val wave = Path().apply {
                                moveTo(0f, y)
                                cubicTo(w * 0.3f, y - 24f, w * 0.7f, y + 24f, w, y)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(wave, Color(0xFF72EFDD).copy(alpha = 0.14f + i * 0.05f))
                        }
                        // Waterfall streaks
                        for (i in 0..6) {
                            val x = w * (0.28f + i * 0.07f)
                            drawLine(
                                color = Color.White.copy(alpha = 0.28f),
                                start = Offset(x, 0f),
                                end = Offset(x, h * 0.65f),
                                strokeWidth = 6f + (i % 3) * 3f
                            )
                        }
                    }
                    "crystal_ice" -> {
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0C223D), Color(0xFF1F618D), Color(0xFF64DFDF))
                            )
                        )
                        for (i in 0..5) {
                            val baseX = w * (i * 0.2f)
                            val peak = Path().apply {
                                moveTo(baseX - 40f, h)
                                lineTo(baseX + 35f, h * (0.25f + (i % 3) * 0.14f))
                                lineTo(baseX + 110f, h)
                                close()
                            }
                            drawPath(peak, Color(0xFFD6F5FF).copy(alpha = 0.28f + (i % 2) * 0.16f))
                        }
                        for (i in 0..18) {
                            drawCircle(
                                Color.White.copy(alpha = 0.55f),
                                radius = 3f + (i % 4),
                                center = Offset(((i * 67) % 100) / 100f * w, ((i * 39) % 100) / 100f * h)
                            )
                        }
                    }
                    "fire_light" -> {
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFFD600), Color(0xFFFF6D00), Color(0xFF4A0E0E)),
                                center = Offset(w * 0.5f, h * 0.35f),
                                radius = w * 0.9f
                            )
                        )
                        for (i in 0..11) {
                            val angle = i * (Math.PI / 6.0)
                            drawLine(
                                color = Color(0xFFFFEA70).copy(alpha = 0.25f),
                                start = Offset(w * 0.5f, h * 0.35f),
                                end = Offset(
                                    w * 0.5f + cos(angle).toFloat() * w,
                                    h * 0.35f + sin(angle).toFloat() * h
                                ),
                                strokeWidth = 10f
                            )
                        }
                    }
                    "space_station" -> {
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color(0xFF040717), Color(0xFF1A1A4E), Color(0xFF3A0CA3))
                            )
                        )
                        // Orbit rings
                        drawOval(
                            color = Color(0xFF4CC9F0).copy(alpha = 0.45f),
                            topLeft = Offset(w * 0.08f, h * 0.2f),
                            size = Size(w * 0.84f, h * 0.42f),
                            style = Stroke(width = 4f)
                        )
                        drawCircle(
                            Brush.radialGradient(listOf(Color(0xFF8338EC), Color(0xFF1E3A8A))),
                            radius = w * 0.16f,
                            center = Offset(w * 0.72f, h * 0.32f)
                        )
                        for (i in 0..22) {
                            drawCircle(
                                Color.White.copy(alpha = 0.65f),
                                radius = 2.5f + (i % 3),
                                center = Offset(((i * 53) % 100) / 100f * w, ((i * 31) % 100) / 100f * h)
                            )
                        }
                    }
                    else -> { // training_world
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color(0xFF071A24), Color(0xFF0B2F3B), Color(0xFF06101C))
                            )
                        )
                        val step = 38f
                        var gx = 0f
                        while (gx < w) {
                            drawLine(Color(0xFF22E58B).copy(alpha = 0.2f), Offset(gx, 0f), Offset(gx, h), 1.5f)
                            gx += step
                        }
                        var gy = 0f
                        while (gy < h) {
                            drawLine(Color(0xFF1E90FF).copy(alpha = 0.2f), Offset(0f, gy), Offset(w, gy), 1.5f)
                            gy += step
                        }
                        drawCircle(
                            color = Color(0xFF22E58B).copy(alpha = 0.35f),
                            radius = w * 0.35f,
                            center = Offset(w * 0.5f, h * 0.5f),
                            style = Stroke(width = 4f)
                        )
                    }
                }
            }
        }
    }
}
