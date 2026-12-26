package com.example.ui.drawing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.sqrt

enum class DrawingVersion(val label: String, val shortLabel: String, val description: String) {
    ORIGINAL("Original Reference", "Original", "Full-color reference image to zoom and study."),
    COLORING_BW("B&W Coloring Page", "Coloring", "Clean enclosed black outlines on white paper."),
    EASY("Easy Drawing", "Easy", "Simplified bold shapes for beginner artists."),
    DETAILED("Detailed Drawing", "Detailed", "Fine armor plates, symbols, and pattern lines."),
    SKETCH("Pencil Sketch", "Sketch", "Authentic graphite pencil-sketch shading guide.")
}

/**
 * Generates 5 genuinely distinct drawing/coloring versions from ANY superhero
 * or world reference image (bundled drawable OR user-uploaded photo).
 */
object TemplateGenerator {

    private fun scaleToFit(src: Bitmap, maxDim: Int = 620): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = maxDim.toFloat() / maxOf(w, h)
        val nw = (w * ratio).toInt().coerceAtLeast(1)
        val nh = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, nw, nh, true)
    }

    private fun toGrayscale(src: Bitmap): IntArray {
        val w = src.width
        val h = src.height
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        val gray = IntArray(w * h)
        for (i in px.indices) {
            val c = px[i]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            gray[i] = ((r * 30 + g * 59 + b * 11) / 100).coerceIn(0, 255)
        }
        return gray
    }

    private fun boxBlur(gray: IntArray, w: Int, h: Int, radius: Int): IntArray {
        val tmp = IntArray(w * h)
        val out = IntArray(w * h)
        // Horizontal pass
        for (y in 0 until h) {
            val row = y * w
            var sum = 0
            var count = 0
            for (x in 0..radius.coerceAtMost(w - 1)) {
                sum += gray[row + x]
                count++
            }
            for (x in 0 until w) {
                tmp[row + x] = sum / count
                val addIdx = x + radius + 1
                if (addIdx < w) {
                    sum += gray[row + addIdx]
                    count++
                }
                val remIdx = x - radius
                if (remIdx >= 0) {
                    sum -= gray[row + remIdx]
                    count--
                }
            }
        }
        // Vertical pass
        for (x in 0 until w) {
            var sum = 0
            var count = 0
            for (y in 0..radius.coerceAtMost(h - 1)) {
                sum += tmp[y * w + x]
                count++
            }
            for (y in 0 until h) {
                out[y * w + x] = sum / count
                val addY = y + radius + 1
                if (addY < h) {
                    sum += tmp[addY * w + x]
                    count++
                }
                val remY = y - radius
                if (remY >= 0) {
                    sum -= tmp[remY * w + x]
                    count--
                }
            }
        }
        return out
    }

    private fun sobelEdges(
        gray: IntArray,
        w: Int,
        h: Int,
        threshold: Int,
        transparentBg: Boolean,
        boldLines: Boolean = false
    ): Bitmap {
        val outPx = IntArray(w * h)
        val bg = if (transparentBg) AndroidColor.TRANSPARENT else AndroidColor.WHITE
        val ink = AndroidColor.argb(255, 16, 20, 32)
        for (i in outPx.indices) outPx[i] = bg

        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                val tl = gray[(y - 1) * w + (x - 1)]
                val tc = gray[(y - 1) * w + x]
                val tr = gray[(y - 1) * w + (x + 1)]
                val ml = gray[y * w + (x - 1)]
                val mr = gray[y * w + (x + 1)]
                val bl = gray[(y + 1) * w + (x - 1)]
                val bc = gray[(y + 1) * w + x]
                val br = gray[(y + 1) * w + (x + 1)]

                val gx = -tl + tr - 2 * ml + 2 * mr - bl + br
                val gy = -tl - 2 * tc - tr + bl + 2 * bc + br
                val mag = sqrt((gx * gx + gy * gy).toFloat())
                if (mag >= threshold) {
                    val idx = y * w + x
                    outPx[idx] = ink
                    if (boldLines) {
                        outPx[idx - 1] = ink
                        outPx[idx + 1] = ink
                        outPx[idx - w] = ink
                        outPx[idx + w] = ink
                    }
                }
            }
        }
        return Bitmap.createBitmap(outPx, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun generateSketch(gray: IntArray, w: Int, h: Int): Bitmap {
        val inv = IntArray(w * h) { 255 - gray[it] }
        val blurredInv = boxBlur(inv, w, h, radius = 8)
        val outPx = IntArray(w * h)
        for (i in gray.indices) {
            val base = gray[i]
            val blend = blurredInv[i]
            val dodged = if (blend >= 254) 255 else ((base * 255) / (255 - blend)).coerceIn(0, 255)
            // Soft graphite warmth
            val tone = dodged.coerceIn(0, 255)
            val r = (tone * 0.98f).toInt()
            val g = (tone * 0.98f).toInt()
            val b = tone
            outPx[i] = AndroidColor.argb(255, r, g, b)
        }
        return Bitmap.createBitmap(outPx, w, h, Bitmap.Config.ARGB_8888)
    }

    fun generateVersion(
        src: Bitmap,
        version: DrawingVersion,
        transparentBg: Boolean = false
    ): Bitmap {
        val scaled = scaleToFit(src, maxDim = 560)
        return when (version) {
            DrawingVersion.ORIGINAL -> scaled.copy(Bitmap.Config.ARGB_8888, false)
            DrawingVersion.COLORING_BW -> {
                val smooth = boxBlur(toGrayscale(scaled), scaled.width, scaled.height, radius = 1)
                sobelEdges(smooth, scaled.width, scaled.height, threshold = 68, transparentBg = transparentBg, boldLines = true)
            }
            DrawingVersion.EASY -> {
                val smooth = boxBlur(toGrayscale(scaled), scaled.width, scaled.height, radius = 3)
                sobelEdges(smooth, scaled.width, scaled.height, threshold = 58, transparentBg = transparentBg, boldLines = true)
            }
            DrawingVersion.DETAILED -> {
                val raw = toGrayscale(scaled)
                sobelEdges(raw, scaled.width, scaled.height, threshold = 42, transparentBg = transparentBg, boldLines = false)
            }
            DrawingVersion.SKETCH -> {
                generateSketch(toGrayscale(scaled), scaled.width, scaled.height)
            }
        }
    }

    suspend fun loadSourceBitmap(
        context: Context,
        drawableRes: Int?,
        filePath: String?
    ): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            when {
                !filePath.isNullOrBlank() && File(filePath).exists() -> BitmapFactory.decodeFile(filePath)
                drawableRes != null && drawableRes != 0 -> BitmapFactory.decodeResource(context.resources, drawableRes)
                else -> null
            }
        }.getOrNull()
    }

    suspend fun renderVersionCached(
        context: Context,
        cacheKey: String,
        drawableRes: Int?,
        filePath: String?,
        version: DrawingVersion,
        transparentBg: Boolean
    ): Bitmap? = withContext(Dispatchers.IO) {
        val src = loadSourceBitmap(context, drawableRes, filePath) ?: return@withContext null
        val cacheDir = File(context.cacheDir, "tpl_cache").apply { if (!exists()) mkdirs() }
        val safe = cacheKey.replace(Regex("[^a-zA-Z0-9_]"), "_")
        val file = File(cacheDir, "${safe}_${version.name}_${if (transparentBg) "t" else "w"}.png")
        if (file.exists()) {
            BitmapFactory.decodeFile(file.absolutePath)?.let { return@withContext it }
        }
        val out = generateVersion(src, version, transparentBg)
        runCatching {
            FileOutputStream(file).use { out.compress(Bitmap.CompressFormat.PNG, 92, it) }
        }
        out
    }

    /** Copies a Photo Picker URI into private app storage (zero broad permissions) and returns file path. */
    suspend fun importHeroPhoto(context: Context, uri: Uri, heroId: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "hero_refs").apply { if (!exists()) mkdirs() }
            val input = context.contentResolver.openInputStream(uri) ?: return@runCatching null
            val raw = BitmapFactory.decodeStream(input)
            input.close()
            if (raw == null) return@runCatching null
            val scaled = scaleToFit(raw, maxDim = 760)
            val file = File(dir, "ref_${heroId}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { scaled.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            // Also pre-warm a transparent B&W outline PNG for fast coloring studio entry
            val bwOutline = generateVersion(scaled, DrawingVersion.COLORING_BW, transparentBg = true)
            val outlineFile = File(dir, "outline_${heroId}.png")
            FileOutputStream(outlineFile).use { bwOutline.compress(Bitmap.CompressFormat.PNG, 92, it) }
            bwOutline.recycle()
            if (scaled !== raw) scaled.recycle()
            raw.recycle()
            file.absolutePath
        }.getOrNull()
    }

    fun isDarkPixel(c: Int): Boolean {
        val a = (c ushr 24) and 0xFF
        if (a < 80) return false
        val r = (c shr 16) and 0xFF
        val g = (c shr 8) and 0xFF
        val b = c and 0xFF
        return abs(r + g + b) < 280
    }
}
