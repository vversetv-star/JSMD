package com.example.ui.drawing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.data.model.BrushTool
import com.example.data.model.CanvasBackground
import com.example.data.model.HeroProfile
import com.example.data.model.PaletteColor
import com.example.data.model.StickerAsset
import com.example.data.model.StickerKind
import com.example.data.model.TemplateKind
import java.io.ByteArrayOutputStream
import java.util.ArrayDeque
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class PlacedSticker(
    val uid: Long,
    val asset: StickerAsset,
    val normX: Float = 0.5f,
    val normY: Float = 0.5f,
    val scale: Float = 1.0f,
    val rotation: Float = 0f
)

/**
 * Pure Android Canvas drawing engine supporting 14 real brush/art tools,
 * flood fill, eyedropper, undo/redo history, glitter/gradient/magic strokes,
 * and PNG compositing for saving/exporting.
 */
class DrawingEngine(
    val width: Int = 900,
    val height: Int = 1020
) {
    val paintBitmap: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    private val canvas = AndroidCanvas(paintBitmap)

    private val undoStack = ArrayDeque<ByteArray>()
    private val redoStack = ArrayDeque<ByteArray>()
    private val maxHistory = 16
    private var magicHue = 0f

    var onVersionBump: (() -> Unit)? = null

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun pushUndoSnapshot() {
        val stream = ByteArrayOutputStream(32 * 1024)
        paintBitmap.compress(Bitmap.CompressFormat.PNG, 85, stream)
        undoStack.addLast(stream.toByteArray())
        while (undoStack.size > maxHistory) undoStack.removeFirst()
        redoStack.clear()
    }

    fun undo(): Boolean {
        if (undoStack.isEmpty()) return false
        val current = ByteArrayOutputStream(32 * 1024).also {
            paintBitmap.compress(Bitmap.CompressFormat.PNG, 85, it)
        }.toByteArray()
        redoStack.addLast(current)
        restorePng(undoStack.removeLast())
        onVersionBump?.invoke()
        return true
    }

    fun redo(): Boolean {
        if (redoStack.isEmpty()) return false
        val current = ByteArrayOutputStream(32 * 1024).also {
            paintBitmap.compress(Bitmap.CompressFormat.PNG, 85, it)
        }.toByteArray()
        undoStack.addLast(current)
        restorePng(redoStack.removeLast())
        onVersionBump?.invoke()
        return true
    }

    private fun restorePng(bytes: ByteArray) {
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return
        clearRaw()
        canvas.drawBitmap(decoded, 0f, 0f, null)
        decoded.recycle()
    }

    fun loadSavedFile(path: String): Boolean {
        val decoded = BitmapFactory.decodeFile(path) ?: return false
        clearRaw()
        val dest = RectF(0f, 0f, width.toFloat(), height.toFloat())
        canvas.drawBitmap(decoded, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
        decoded.recycle()
        undoStack.clear()
        redoStack.clear()
        onVersionBump?.invoke()
        return true
    }

    fun clearCanvas() {
        pushUndoSnapshot()
        clearRaw()
        onVersionBump?.invoke()
    }

    private fun clearRaw() {
        canvas.drawColor(AndroidColor.TRANSPARENT, PorterDuff.Mode.CLEAR)
    }

    fun sampleColor(x: Float, y: Float, background: CanvasBackground): Color {
        val ix = x.toInt().coerceIn(0, width - 1)
        val iy = y.toInt().coerceIn(0, height - 1)
        val pixel = paintBitmap.getPixel(ix, iy)
        if (AndroidColor.alpha(pixel) > 40) return Color(pixel)
        return when (background) {
            CanvasBackground.WHITE -> Color.White
            CanvasBackground.DARK_COSMOS -> Color(0xFF0A1228)
            else -> Color(0xFF1E90FF)
        }
    }

    /**
     * Boundary-aware flood fill: respects BOTH existing paint strokes AND the active
     * black outline template so helmet, eyes, chest core, arms, and boots stay neatly inside lines.
     */
    fun floodFill(
        x: Float,
        y: Float,
        fillColor: PaletteColor,
        outlineMask: Bitmap? = null,
        opacity: Float = 1f
    ) {
        val sx = x.toInt().coerceIn(0, width - 1)
        val sy = y.toInt().coerceIn(0, height - 1)

        // Prepare scaled barrier mask matching canvas coordinates
        val maskPixels: IntArray? = outlineMask?.let { raw ->
            val scaled = Bitmap.createScaledBitmap(raw, width, height, false)
            val arr = IntArray(width * height)
            scaled.getPixels(arr, 0, width, 0, 0, width, height)
            if (scaled !== raw) scaled.recycle()
            arr
        }

        val startIdx = sy * width + sx
        if (maskPixels != null && TemplateGenerator.isDarkPixel(maskPixels[startIdx])) {
            return // tapped directly on a black outline line
        }

        val targetColor = paintBitmap.getPixel(sx, sy)
        val alphaByte = (opacity.coerceIn(0.15f, 1f) * 255).toInt()
        val replacement = AndroidColor.argb(
            alphaByte,
            AndroidColor.red(fillColor.color.toArgb()),
            AndroidColor.green(fillColor.color.toArgb()),
            AndroidColor.blue(fillColor.color.toArgb())
        )
        if (colorsClose(targetColor, replacement, 12)) return

        pushUndoSnapshot()
        val pixels = IntArray(width * height)
        paintBitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val queue = IntArray(width * height)
        var head = 0
        var tail = 0
        val visited = BooleanArray(width * height)

        queue[tail++] = startIdx
        visited[startIdx] = true

        while (head < tail) {
            val idx = queue[head++]
            val px = idx % width
            val py = idx / width
            pixels[idx] = if (fillColor.isGradient && fillColor.secondaryColor != null) {
                val t = py.toFloat() / height
                val secArgb = AndroidColor.argb(
                    alphaByte,
                    AndroidColor.red(fillColor.secondaryColor.toArgb()),
                    AndroidColor.green(fillColor.secondaryColor.toArgb()),
                    AndroidColor.blue(fillColor.secondaryColor.toArgb())
                )
                blendArgb(replacement, secArgb, t)
            } else replacement

            if (px > 0) {
                val n = idx - 1
                if (!visited[n] && (maskPixels == null || !TemplateGenerator.isDarkPixel(maskPixels[n])) && colorsClose(pixels[n], targetColor, 42)) {
                    visited[n] = true; queue[tail++] = n
                }
            }
            if (px < width - 1) {
                val n = idx + 1
                if (!visited[n] && (maskPixels == null || !TemplateGenerator.isDarkPixel(maskPixels[n])) && colorsClose(pixels[n], targetColor, 42)) {
                    visited[n] = true; queue[tail++] = n
                }
            }
            if (py > 0) {
                val n = idx - width
                if (!visited[n] && (maskPixels == null || !TemplateGenerator.isDarkPixel(maskPixels[n])) && colorsClose(pixels[n], targetColor, 42)) {
                    visited[n] = true; queue[tail++] = n
                }
            }
            if (py < height - 1) {
                val n = idx + width
                if (!visited[n] && (maskPixels == null || !TemplateGenerator.isDarkPixel(maskPixels[n])) && colorsClose(pixels[n], targetColor, 42)) {
                    visited[n] = true; queue[tail++] = n
                }
            }
        }

        paintBitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        onVersionBump?.invoke()
    }

    private fun colorsClose(c1: Int, c2: Int, tolerance: Int): Boolean {
        val a1 = AndroidColor.alpha(c1)
        val a2 = AndroidColor.alpha(c2)
        if (a1 < 20 && a2 < 20) return true
        return abs(a1 - a2) <= tolerance &&
            abs(AndroidColor.red(c1) - AndroidColor.red(c2)) <= tolerance &&
            abs(AndroidColor.green(c1) - AndroidColor.green(c2)) <= tolerance &&
            abs(AndroidColor.blue(c1) - AndroidColor.blue(c2)) <= tolerance
    }

    private fun blendArgb(c1: Int, c2: Int, t: Float): Int {
        val inv = 1f - t
        return AndroidColor.argb(
            (AndroidColor.alpha(c1) * inv + AndroidColor.alpha(c2) * t).toInt(),
            (AndroidColor.red(c1) * inv + AndroidColor.red(c2) * t).toInt(),
            (AndroidColor.green(c1) * inv + AndroidColor.green(c2) * t).toInt(),
            (AndroidColor.blue(c1) * inv + AndroidColor.blue(c2) * t).toInt()
        )
    }

    fun strokeSegment(
        from: Offset,
        to: Offset,
        tool: BrushTool,
        paletteColor: PaletteColor,
        brushSize: Float,
        opacity: Float = 1f
    ) {
        val opScale = opacity.coerceIn(0.1f, 1f)
        val effectiveColor = when {
            tool == BrushTool.MAGIC -> {
                magicHue = (magicHue + 10f) % 360f
                AndroidColor.HSVToColor(floatArrayOf(magicHue, 0.92f, 1f))
            }
            paletteColor.isGradient && paletteColor.secondaryColor != null -> {
                val t = ((to.x / width) + (to.y / height)) * 0.5f
                blendArgb(paletteColor.color.toArgb(), paletteColor.secondaryColor.toArgb(), t.coerceIn(0f, 1f))
            }
            else -> paletteColor.color.toArgb()
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = effectiveColor
            strokeWidth = brushSize
            alpha = (255 * opScale).toInt()
        }

        when (tool) {
            BrushTool.ERASER -> {
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                paint.strokeWidth = brushSize * 1.45f
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
            }
            BrushTool.PENCIL -> {
                paint.strokeWidth = (brushSize * 0.42f).coerceAtLeast(2.5f)
                paint.alpha = (205 * opScale).toInt()
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
                paint.alpha = (110 * opScale).toInt()
                canvas.drawLine(from.x + 1.2f, from.y + 0.8f, to.x + 1.2f, to.y + 0.8f, paint)
            }
            BrushTool.PAINTBRUSH -> {
                paint.strokeWidth = brushSize * 1.05f
                paint.alpha = (235 * opScale).toInt()
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
            }
            BrushTool.FINE_MARKER -> {
                paint.strokeWidth = (brushSize * 0.55f).coerceAtLeast(4f)
                paint.alpha = (255 * opScale).toInt()
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
            }
            BrushTool.THICK_MARKER -> {
                paint.strokeCap = Paint.Cap.SQUARE
                paint.strokeWidth = brushSize * 1.75f
                paint.alpha = (195 * opScale).toInt()
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
            }
            BrushTool.CRAYON -> {
                val dist = hypot(to.x - from.x, to.y - from.y).coerceAtLeast(1f)
                val steps = (dist / 2.5f).toInt().coerceAtLeast(1)
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = effectiveColor }
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val cx = from.x + (to.x - from.x) * t
                    val cy = from.y + (to.y - from.y) * t
                    repeat(6) {
                        val rx = (Random.nextFloat() - 0.5f) * brushSize
                        val ry = (Random.nextFloat() - 0.5f) * brushSize
                        dotPaint.alpha = (Random.nextInt(90, 210) * opScale).toInt()
                        canvas.drawCircle(cx + rx, cy + ry, Random.nextFloat() * 2.8f + 1.2f, dotPaint)
                    }
                }
            }
            BrushTool.WATERCOLOR -> {
                val wash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                    color = effectiveColor
                    strokeWidth = brushSize * 2.1f
                    alpha = (46 * opScale).toInt().coerceAtLeast(8)
                    maskFilter = BlurMaskFilter(brushSize * 0.55f + 2f, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawLine(from.x, from.y, to.x, to.y, wash)
            }
            BrushTool.SPRAY -> {
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = effectiveColor }
                val count = (brushSize * 1.4f).toInt().coerceIn(10, 40)
                repeat(count) {
                    val angle = Random.nextFloat() * (2f * PI.toFloat())
                    val radius = Random.nextFloat() * brushSize * 1.25f
                    dotPaint.alpha = (Random.nextInt(60, 175) * opScale).toInt()
                    canvas.drawCircle(
                        to.x + cos(angle) * radius,
                        to.y + sin(angle) * radius,
                        Random.nextFloat() * 2.4f + 1f,
                        dotPaint
                    )
                }
            }
            BrushTool.GLOW -> {
                paint.strokeWidth = brushSize * 1.7f
                paint.alpha = (115 * opScale).toInt()
                paint.maskFilter = BlurMaskFilter(brushSize * 0.85f + 4f, BlurMaskFilter.Blur.NORMAL)
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
                paint.maskFilter = null
                paint.strokeWidth = brushSize * 0.55f
                paint.color = AndroidColor.WHITE
                paint.alpha = (230 * opScale).toInt()
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
            }
            BrushTool.NEON -> {
                paint.strokeWidth = brushSize * 2.1f
                paint.alpha = (140 * opScale).toInt()
                paint.maskFilter = BlurMaskFilter(brushSize + 6f, BlurMaskFilter.Blur.NORMAL)
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
                paint.maskFilter = null
                paint.strokeWidth = brushSize * 0.72f
                paint.alpha = (255 * opScale).toInt()
                paint.color = effectiveColor
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
                paint.strokeWidth = brushSize * 0.28f
                paint.color = AndroidColor.WHITE
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
            }
            BrushTool.MAGIC -> {
                paint.strokeWidth = brushSize * 1.55f
                paint.alpha = (135 * opScale).toInt()
                paint.maskFilter = BlurMaskFilter(brushSize * 0.75f + 4f, BlurMaskFilter.Blur.NORMAL)
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
                paint.maskFilter = null
                paint.strokeWidth = brushSize * 0.48f
                paint.color = AndroidColor.WHITE
                paint.alpha = (240 * opScale).toInt()
                canvas.drawLine(from.x, from.y, to.x, to.y, paint)
                // Magic particle sparkles
                val spark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = effectiveColor }
                repeat(4) {
                    val ox = (Random.nextFloat() - 0.5f) * brushSize * 2.4f
                    val oy = (Random.nextFloat() - 0.5f) * brushSize * 2.4f
                    spark.color = if (it % 2 == 0) AndroidColor.WHITE else effectiveColor
                    spark.alpha = (255 * opScale).toInt()
                    canvas.drawCircle(to.x + ox, to.y + oy, Random.nextFloat() * 3.8f + 1.5f, spark)
                }
            }
            else -> Unit
        }

        // Extra glitter flecks for any Glitter/Magical palette color
        if (paletteColor.isGlitter && tool != BrushTool.ERASER) {
            val glint = Paint(Paint.ANTI_ALIAS_FLAG)
            repeat(3) {
                val ox = (Random.nextFloat() - 0.5f) * brushSize * 1.8f
                val oy = (Random.nextFloat() - 0.5f) * brushSize * 1.8f
                glint.color = if (Random.nextBoolean()) AndroidColor.WHITE else (paletteColor.secondaryColor?.toArgb() ?: effectiveColor)
                glint.alpha = Random.nextInt(160, 255)
                canvas.drawCircle(to.x + ox, to.y + oy, Random.nextFloat() * 2.6f + 1.1f, glint)
            }
        }
        onVersionBump?.invoke()
    }

    fun stampSticker(sticker: PlacedSticker) {
        pushUndoSnapshot()
        drawStickerOnCanvas(canvas, sticker)
        onVersionBump?.invoke()
    }

    private fun drawStickerOnCanvas(target: AndroidCanvas, s: PlacedSticker) {
        val cx = s.normX * width
        val cy = s.normY * height
        val r = 68f * s.scale
        target.save()
        target.translate(cx, cy)
        target.rotate(s.rotation)
        val pPrimary = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = s.asset.primaryColor.toArgb() }
        val pSecondary = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = s.asset.secondaryColor.toArgb() }
        val pStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            style = Paint.Style.STROKE
            strokeWidth = r * 0.1f
        }
        when (s.asset.kind) {
            StickerKind.ENERGY_CORE -> {
                pPrimary.alpha = 180
                target.drawCircle(0f, 0f, r, pPrimary)
                pPrimary.alpha = 255
                target.drawCircle(0f, 0f, r * 0.6f, pStroke)
                target.drawCircle(0f, 0f, r * 0.34f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.WHITE })
            }
            StickerKind.STAR -> {
                val path = android.graphics.Path().apply {
                    for (i in 0 until 10) {
                        val rr = if (i % 2 == 0) r else r * 0.45f
                        val a = -PI / 2.0 + i * PI / 5.0
                        val px = (cos(a) * rr).toFloat()
                        val py = (sin(a) * rr).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                target.drawPath(path, pPrimary)
                target.drawPath(path, pStroke)
            }
            StickerKind.LIGHTNING -> {
                val bolt = android.graphics.Path().apply {
                    moveTo(r * 0.2f, -r); lineTo(-r * 0.45f, r * 0.06f); lineTo(r * 0.05f, r * 0.06f)
                    lineTo(-r * 0.25f, r); lineTo(r * 0.5f, -r * 0.1f); lineTo(0f, -r * 0.1f); close()
                }
                target.drawPath(bolt, pPrimary)
                target.drawPath(bolt, pStroke)
            }
            StickerKind.PLANET -> {
                pSecondary.style = Paint.Style.STROKE
                pSecondary.strokeWidth = r * 0.14f
                target.drawOval(RectF(-r * 1.1f, -r * 0.25f, r * 1.1f, r * 0.25f), pSecondary)
                target.drawCircle(0f, 0f, r * 0.65f, pPrimary)
            }
            StickerKind.RAINBOW -> {
                val cols = listOf(0xFFFF2A4B.toInt(), 0xFFFFA500.toInt(), 0xFFFFE042.toInt(), 0xFF22E58B.toInt(), 0xFF1E90FF.toInt(), 0xFFA259FF.toInt())
                val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = r * 0.12f; strokeCap = Paint.Cap.ROUND }
                cols.forEachIndexed { i, col ->
                    rp.color = col
                    val inset = i * r * 0.12f
                    target.drawArc(RectF(-r + inset, -r * 0.5f + inset, r - inset, r * 1.3f - inset), 180f, 180f, false, rp)
                }
            }
            else -> {
                val diamond = android.graphics.Path().apply {
                    moveTo(0f, -r); lineTo(r * 0.78f, -r * 0.35f); lineTo(r * 0.6f, r * 0.55f)
                    lineTo(0f, r); lineTo(-r * 0.6f, r * 0.55f); lineTo(-r * 0.78f, -r * 0.35f); close()
                }
                target.drawPath(diamond, pPrimary)
                target.drawPath(diamond, pStroke)
                target.drawCircle(0f, 0f, r * 0.28f, pSecondary)
            }
        }
        target.restore()
    }

    /** Composites background + painted layer + optional hero/override outline + pending stickers into a PNG bitmap. */
    fun buildCompositeBitmap(
        context: Context,
        hero: HeroProfile,
        template: TemplateKind,
        showTemplateOutline: Boolean,
        background: CanvasBackground,
        worldThemeColor: Color,
        pendingStickers: List<PlacedSticker>,
        outlineOverrideBitmap: Bitmap? = null
    ): Bitmap {
        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(out)
        when (background) {
            CanvasBackground.WHITE -> c.drawColor(AndroidColor.WHITE)
            CanvasBackground.DARK_COSMOS -> c.drawColor(AndroidColor.parseColor("#080E22"))
            CanvasBackground.WORLD_SCENE -> c.drawColor(worldThemeColor.copy(alpha = 1f).toArgb())
            CanvasBackground.TRANSPARENT -> c.drawColor(AndroidColor.TRANSPARENT)
        }
        c.drawBitmap(paintBitmap, 0f, 0f, null)
        if (showTemplateOutline) {
            val dest = RectF(0f, 0f, width.toFloat(), height.toFloat())
            val p = Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = 240 }
            if (outlineOverrideBitmap != null && !outlineOverrideBitmap.isRecycled) {
                c.drawBitmap(outlineOverrideBitmap, null, dest, p)
            } else {
                val outlineRes = outlineResForTemplate(hero, template)
                val outlineBmp = BitmapFactory.decodeResource(context.resources, outlineRes)
                if (outlineBmp != null) {
                    c.drawBitmap(outlineBmp, null, dest, p)
                    outlineBmp.recycle()
                }
            }
        }
        pendingStickers.forEach { drawStickerOnCanvas(c, it) }
        return out
    }

    companion object {
        fun outlineResForTemplate(hero: HeroProfile, template: TemplateKind): Int {
            return when (template) {
                TemplateKind.HELMET, TemplateKind.FACE_MASK -> hero.helmetOutlineRes
                TemplateKind.CHEST_ARMOR, TemplateKind.ARMS_GLOVES -> hero.chestOutlineRes
                else -> hero.fullOutlineRes
            }
        }
    }
}
