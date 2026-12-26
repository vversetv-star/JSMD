package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.StickerAsset
import com.example.data.model.StickerKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StickerIcon(
    sticker: StickerAsset,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        drawStickerShape(
            kind = sticker.kind,
            primary = sticker.primaryColor,
            secondary = sticker.secondaryColor,
            center = Offset(this.size.width / 2f, this.size.height / 2f),
            radius = this.size.minDimension * 0.42f
        )
    }
}

fun DrawScope.drawStickerShape(
    kind: StickerKind,
    primary: Color,
    secondary: Color,
    center: Offset,
    radius: Float
) {
    when (kind) {
        StickerKind.MASK_BLUE, StickerKind.MASK_RED -> {
            val mask = Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x + radius * 0.78f, center.y - radius * 0.45f)
                lineTo(center.x + radius * 0.65f, center.y + radius * 0.55f)
                lineTo(center.x, center.y + radius)
                lineTo(center.x - radius * 0.65f, center.y + radius * 0.55f)
                lineTo(center.x - radius * 0.78f, center.y - radius * 0.45f)
                close()
            }
            drawPath(mask, Color(0xFF121828))
            drawPath(mask, primary, style = Stroke(width = radius * 0.12f))
            // Glowing eyes
            val eyeColor = if (kind == StickerKind.MASK_BLUE) Color(0xFF38D4FF) else Color(0xFFFF3A57)
            val leftEye = Path().apply {
                moveTo(center.x - radius * 0.55f, center.y - radius * 0.15f)
                lineTo(center.x - radius * 0.12f, center.y - radius * 0.02f)
                lineTo(center.x - radius * 0.45f, center.y + radius * 0.14f)
                close()
            }
            val rightEye = Path().apply {
                moveTo(center.x + radius * 0.55f, center.y - radius * 0.15f)
                lineTo(center.x + radius * 0.12f, center.y - radius * 0.02f)
                lineTo(center.x + radius * 0.45f, center.y + radius * 0.14f)
                close()
            }
            drawPath(leftEye, eyeColor)
            drawPath(rightEye, eyeColor)
        }
        StickerKind.ENERGY_CORE -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(secondary, primary, Color.Transparent), center, radius * 1.1f),
                radius = radius * 1.1f,
                center = center
            )
            drawCircle(primary, radius * 0.62f, center, style = Stroke(width = radius * 0.14f))
            drawCircle(Color.White, radius * 0.32f, center)
        }
        StickerKind.LIGHTNING -> {
            val bolt = Path().apply {
                moveTo(center.x + radius * 0.2f, center.y - radius)
                lineTo(center.x - radius * 0.45f, center.y + radius * 0.06f)
                lineTo(center.x + radius * 0.05f, center.y + radius * 0.06f)
                lineTo(center.x - radius * 0.25f, center.y + radius)
                lineTo(center.x + radius * 0.5f, center.y - radius * 0.1f)
                lineTo(center.x, center.y - radius * 0.1f)
                close()
            }
            drawPath(bolt, primary)
            drawPath(bolt, secondary, style = Stroke(width = radius * 0.08f))
        }
        StickerKind.STAR -> {
            val star = Path().apply {
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) radius else radius * 0.45f
                    val a = -PI / 2.0 + i * PI / 5.0
                    val x = center.x + (cos(a) * r).toFloat()
                    val y = center.y + (sin(a) * r).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(star, primary)
            drawPath(star, secondary, style = Stroke(width = radius * 0.09f))
        }
        StickerKind.PLANET -> {
            rotate(degrees = -22f, pivot = center) {
                drawOval(
                    color = secondary.copy(alpha = 0.85f),
                    topLeft = Offset(center.x - radius * 1.05f, center.y - radius * 0.25f),
                    size = Size(radius * 2.1f, radius * 0.5f),
                    style = Stroke(width = radius * 0.14f)
                )
            }
            drawCircle(Brush.radialGradient(listOf(secondary, primary), center, radius * 0.7f), radius * 0.65f, center)
        }
        StickerKind.SPACESHIP -> {
            val ship = Path().apply {
                moveTo(center.x, center.y - radius * 0.95f)
                lineTo(center.x + radius * 0.45f, center.y + radius * 0.35f)
                lineTo(center.x + radius * 0.88f, center.y + radius * 0.75f)
                lineTo(center.x + radius * 0.22f, center.y + radius * 0.55f)
                lineTo(center.x, center.y + radius * 0.9f)
                lineTo(center.x - radius * 0.22f, center.y + radius * 0.55f)
                lineTo(center.x - radius * 0.88f, center.y + radius * 0.75f)
                lineTo(center.x - radius * 0.45f, center.y + radius * 0.35f)
                close()
            }
            drawPath(ship, primary)
            drawCircle(secondary, radius * 0.22f, Offset(center.x, center.y - radius * 0.15f))
        }
        StickerKind.CRYSTAL -> {
            val c = Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x + radius * 0.55f, center.y - radius * 0.25f)
                lineTo(center.x + radius * 0.42f, center.y + radius * 0.65f)
                lineTo(center.x, center.y + radius)
                lineTo(center.x - radius * 0.42f, center.y + radius * 0.65f)
                lineTo(center.x - radius * 0.55f, center.y - radius * 0.25f)
                close()
            }
            drawPath(c, Brush.linearGradient(listOf(primary, secondary)))
            drawPath(c, Color.White.copy(alpha = 0.75f), style = Stroke(width = radius * 0.08f))
        }
        StickerKind.CITY_TOWER -> {
            drawRect(primary, Offset(center.x - radius * 0.35f, center.y - radius * 0.85f), Size(radius * 0.7f, radius * 1.75f))
            drawRect(secondary, Offset(center.x - radius * 0.85f, center.y - radius * 0.25f), Size(radius * 0.45f, radius * 1.15f))
            drawRect(secondary, Offset(center.x + radius * 0.4f, center.y - radius * 0.45f), Size(radius * 0.45f, radius * 1.35f))
            drawCircle(Color.Cyan, radius * 0.1f, Offset(center.x, center.y - radius * 0.55f))
            drawCircle(Color.Cyan, radius * 0.1f, Offset(center.x, center.y - radius * 0.2f))
        }
        StickerKind.JNSP_BADGE -> {
            val shield = Path().apply {
                moveTo(center.x, center.y - radius * 0.9f)
                lineTo(center.x + radius * 0.85f, center.y - radius * 0.45f)
                lineTo(center.x + radius * 0.65f, center.y + radius * 0.45f)
                lineTo(center.x, center.y + radius * 0.95f)
                lineTo(center.x - radius * 0.65f, center.y + radius * 0.45f)
                lineTo(center.x - radius * 0.85f, center.y - radius * 0.45f)
                close()
            }
            drawPath(shield, Brush.linearGradient(listOf(primary, secondary)))
            drawPath(shield, Color.White, style = Stroke(width = radius * 0.1f))
            drawCircle(Color.White, radius * 0.24f, center)
        }
        StickerKind.PAINT_SPLASH -> {
            for (i in 0 until 7) {
                val a = i * (2.0 * PI / 7.0)
                val dist = radius * if (i % 2 == 0) 0.58f else 0.42f
                drawCircle(
                    color = if (i % 2 == 0) primary else secondary,
                    radius = radius * if (i % 2 == 0) 0.28f else 0.2f,
                    center = Offset(center.x + (cos(a) * dist).toFloat(), center.y + (sin(a) * dist).toFloat())
                )
            }
            drawCircle(primary, radius * 0.45f, center)
        }
        StickerKind.RAINBOW -> {
            val cols = listOf(Color(0xFFFF2A4B), Color(0xFFFFA500), Color(0xFFFFE042), Color(0xFF22E58B), Color(0xFF1E90FF), Color(0xFFA259FF))
            cols.forEachIndexed { i, col ->
                val inset = i * (radius * 0.12f)
                drawArc(
                    color = col,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius + inset, center.y - radius * 0.55f + inset),
                    size = Size((radius - inset) * 2f, (radius - inset) * 1.9f),
                    style = Stroke(width = radius * 0.12f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
