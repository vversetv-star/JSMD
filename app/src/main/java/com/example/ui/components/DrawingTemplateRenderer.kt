package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.data.model.DrawingDifficulty
import com.example.data.model.DrawingSubject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates crisp black-on-transparent vector coloring & drawing guide Bitmaps
 * for every non-hero category (Animals, Vehicles, Machines, Nature, Fantasy,
 * Buildings, Food & Fruits) at Easy, Medium, and Hard detail levels.
 *
 * Output works directly with the DrawingStudioScreen outline overlay AND the
 * boundary-aware Fill Bucket tool!
 */
object DrawingTemplateRenderer {

    fun renderTemplate(
        subject: DrawingSubject,
        difficulty: DrawingDifficulty,
        width: Int = 720,
        height: Int = 900
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val strokeMain = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 9f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val strokeDetail = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val fillBlack = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.FILL
        }

        val cx = width * 0.5f
        val cy = height * 0.52f
        val s = width.coerceAtMost(height) * 0.36f
        val level = when (difficulty) {
            DrawingDifficulty.EASY -> 0
            DrawingDifficulty.MEDIUM -> 1
            DrawingDifficulty.HARD -> 2
        }

        when (subject.id) {
            "cat" -> drawCat(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "dog" -> drawDog(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "lion" -> drawLion(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "elephant" -> drawElephant(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "rabbit" -> drawRabbit(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "bird" -> drawBird(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "dinosaur" -> drawDinosaur(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "fish" -> drawFish(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "car", "racing_car" -> drawCar(c, cx, cy, s, level, subject.id == "racing_car", strokeMain, strokeDetail)
            "bus" -> drawBus(c, cx, cy, s, level, strokeMain, strokeDetail)
            "truck" -> drawTruck(c, cx, cy, s, level, strokeMain, strokeDetail)
            "train" -> drawTrain(c, cx, cy, s, level, strokeMain, strokeDetail)
            "airplane" -> drawAirplane(c, cx, cy, s, level, strokeMain, strokeDetail)
            "helicopter" -> drawHelicopter(c, cx, cy, s, level, strokeMain, strokeDetail)
            "motorcycle" -> drawMotorcycle(c, cx, cy, s, level, strokeMain, strokeDetail)
            "robot" -> drawRobot(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "tractor" -> drawTractor(c, cx, cy, s, level, strokeMain, strokeDetail)
            "crane" -> drawCrane(c, cx, cy, s, level, strokeMain, strokeDetail)
            "excavator" -> drawExcavator(c, cx, cy, s, level, strokeMain, strokeDetail)
            "tree" -> drawTree(c, cx, cy, s, level, strokeMain, strokeDetail)
            "flower" -> drawFlower(c, cx, cy, s, level, strokeMain, strokeDetail)
            "mountain" -> drawMountains(c, cx, cy, s, level, strokeMain, strokeDetail)
            "ocean" -> drawOcean(c, cx, cy, s, level, strokeMain, strokeDetail)
            "dragon" -> drawDragon(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "unicorn" -> drawUnicorn(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
            "magic_star" -> drawMagicPortal(c, cx, cy, s, level, strokeMain, strokeDetail)
            "house" -> drawHouse(c, cx, cy, s, level, strokeMain, strokeDetail)
            "castle" -> drawCastle(c, cx, cy, s, level, strokeMain, strokeDetail)
            "bridge" -> drawBridge(c, cx, cy, s, level, strokeMain, strokeDetail)
            "city" -> drawCity(c, cx, cy, s, level, strokeMain, strokeDetail)
            "apple" -> drawApple(c, cx, cy, s, level, strokeMain, strokeDetail)
            "banana" -> drawBanana(c, cx, cy, s, level, strokeMain, strokeDetail)
            "cake" -> drawCake(c, cx, cy, s, level, strokeMain, strokeDetail)
            "cupcake" -> drawCupcake(c, cx, cy, s, level, strokeMain, strokeDetail)
            else -> drawRobot(c, cx, cy, s, level, strokeMain, strokeDetail, fillBlack)
        }

        // Subtle corner badge for medium/hard framing
        if (level >= 2) {
            c.drawRoundRect(
                RectF(width * 0.06f, height * 0.06f, width * 0.94f, height * 0.94f),
                24f, 24f,
                strokeDetail.apply { strokeWidth = 3f; color = Color.argb(90, 0, 0, 0) }
            )
        }
        return bmp
    }

    private fun drawCat(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        // Head
        c.drawCircle(cx, cy - s * 0.35f, s * 0.48f, m)
        // Ears
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.4f, cy - s * 0.62f)
            lineTo(cx - s * 0.52f, cy - s * 1.05f)
            lineTo(cx - s * 0.12f, cy - s * 0.78f)
        }, m)
        c.drawPath(Path().apply {
            moveTo(cx + s * 0.4f, cy - s * 0.62f)
            lineTo(cx + s * 0.52f, cy - s * 1.05f)
            lineTo(cx + s * 0.12f, cy - s * 0.78f)
        }, m)
        // Eyes & nose
        c.drawCircle(cx - s * 0.18f, cy - s * 0.38f, s * 0.06f, f)
        c.drawCircle(cx + s * 0.18f, cy - s * 0.38f, s * 0.06f, f)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.06f, cy - s * 0.24f)
            lineTo(cx + s * 0.06f, cy - s * 0.24f)
            lineTo(cx, cy - s * 0.16f)
            close()
        }, m)
        // Body
        c.drawOval(RectF(cx - s * 0.42f, cy + s * 0.08f, cx + s * 0.42f, cy + s * 0.95f), m)
        // Tail
        c.drawPath(Path().apply {
            moveTo(cx + s * 0.38f, cy + s * 0.72f)
            cubicTo(cx + s * 0.95f, cy + s * 0.75f, cx + s * 0.92f, cy + s * 0.1f, cx + s * 0.68f, cy + s * 0.15f)
        }, m)
        if (lvl >= 1) {
            // Whiskers + paws
            for (dy in listOf(-0.26f, -0.18f, -0.10f)) {
                c.drawLine(cx - s * 0.25f, cy + s * dy, cx - s * 0.62f, cy + s * (dy - 0.03f), d)
                c.drawLine(cx + s * 0.25f, cy + s * dy, cx + s * 0.62f, cy + s * (dy - 0.03f), d)
            }
            c.drawOval(RectF(cx - s * 0.32f, cy + s * 0.80f, cx - s * 0.06f, cy + s * 1.0f), m)
            c.drawOval(RectF(cx + s * 0.06f, cy + s * 0.80f, cx + s * 0.32f, cy + s * 1.0f), m)
        }
        if (lvl >= 2) {
            // Inner ears, collar, forehead stripes
            c.drawCircle(cx, cy + s * 0.16f, s * 0.08f, d)
            c.drawLine(cx - s * 0.08f, cy - s * 0.70f, cx - s * 0.08f, cy - s * 0.56f, d)
            c.drawLine(cx, cy - s * 0.74f, cx, cy - s * 0.55f, d)
            c.drawLine(cx + s * 0.08f, cy - s * 0.70f, cx + s * 0.08f, cy - s * 0.56f, d)
            c.drawArc(RectF(cx - s * 0.26f, cy + s * 0.26f, cx + s * 0.26f, cy + s * 0.78f), 0f, 360f, false, d)
        }
    }

    private fun drawDog(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        c.drawCircle(cx, cy - s * 0.35f, s * 0.45f, m)
        // Floppy ears
        c.drawOval(RectF(cx - s * 0.68f, cy - s * 0.62f, cx - s * 0.35f, cy - s * 0.02f), m)
        c.drawOval(RectF(cx + s * 0.35f, cy - s * 0.62f, cx + s * 0.68f, cy - s * 0.02f), m)
        c.drawCircle(cx - s * 0.16f, cy - s * 0.42f, s * 0.06f, f)
        c.drawCircle(cx + s * 0.16f, cy - s * 0.42f, s * 0.06f, f)
        c.drawOval(RectF(cx - s * 0.16f, cy - s * 0.28f, cx + s * 0.16f, cy - s * 0.12f), m)
        c.drawOval(RectF(cx - s * 0.42f, cy + s * 0.06f, cx + s * 0.42f, cy + s * 0.92f), m)
        if (lvl >= 1) {
            c.drawPath(Path().apply {
                moveTo(cx + s * 0.38f, cy + s * 0.55f)
                quadTo(cx + s * 0.85f, cy + s * 0.25f, cx + s * 0.66f, cy - s * 0.04f)
            }, m)
            c.drawArc(RectF(cx - s * 0.14f, cy - s * 0.16f, cx + s * 0.14f, cy - s * 0.02f), 0f, 180f, false, d)
        }
        if (lvl >= 2) {
            c.drawOval(RectF(cx - s * 0.35f, cy + s * 0.26f, cx - s * 0.05f, cy + s * 0.56f), d)
            c.drawRoundRect(RectF(cx - s * 0.32f, cy + s * 0.06f, cx + s * 0.32f, cy + s * 0.16f), 8f, 8f, d)
            c.drawCircle(cx, cy + s * 0.22f, s * 0.07f, d)
        }
    }

    private fun drawLion(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        val manePath = Path()
        val spikes = if (lvl == 0) 10 else if (lvl == 1) 14 else 18
        for (i in 0 until spikes * 2) {
            val ang = i * PI / spikes
            val rad = if (i % 2 == 0) s * 0.72f else s * 0.54f
            val x = cx + (cos(ang) * rad).toFloat()
            val y = cy - s * 0.28f + (sin(ang) * rad).toFloat()
            if (i == 0) manePath.moveTo(x, y) else manePath.lineTo(x, y)
        }
        manePath.close()
        c.drawPath(manePath, m)
        c.drawCircle(cx, cy - s * 0.28f, s * 0.42f, m)
        c.drawCircle(cx - s * 0.15f, cy - s * 0.34f, s * 0.055f, f)
        c.drawCircle(cx + s * 0.15f, cy - s * 0.34f, s * 0.055f, f)
        c.drawOval(RectF(cx - s * 0.1f, cy - s * 0.22f, cx + s * 0.1f, cy - s * 0.10f), m)
        c.drawRoundRect(RectF(cx - s * 0.36f, cy + s * 0.32f, cx + s * 0.36f, cy + s * 0.96f), s * 0.2f, s * 0.2f, m)
        if (lvl >= 1) {
            c.drawPath(Path().apply {
                moveTo(cx + s * 0.36f, cy + s * 0.78f)
                quadTo(cx + s * 0.84f, cy + s * 0.65f, cx + s * 0.76f, cy + s * 0.30f)
            }, m)
            c.drawOval(RectF(cx + s * 0.68f, cy + s * 0.18f, cx + s * 0.84f, cy + s * 0.34f), m)
        }
        if (lvl >= 2) {
            c.drawArc(RectF(cx - s * 0.22f, cy - s * 0.16f, cx, cy - s * 0.02f), 0f, 180f, false, d)
            c.drawArc(RectF(cx, cy - s * 0.16f, cx + s * 0.22f, cy - s * 0.02f), 0f, 180f, false, d)
        }
    }

    private fun drawElephant(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        c.drawOval(RectF(cx - s * 0.85f, cy - s * 0.55f, cx - s * 0.25f, cy + s * 0.18f), m)
        c.drawOval(RectF(cx + s * 0.25f, cy - s * 0.55f, cx + s * 0.85f, cy + s * 0.18f), m)
        c.drawCircle(cx, cy - s * 0.22f, s * 0.44f, m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.12f, cy - s * 0.10f)
            cubicTo(cx - s * 0.16f, cy + s * 0.45f, cx + s * 0.06f, cy + s * 0.70f, cx + s * 0.24f, cy + s * 0.56f)
            cubicTo(cx + s * 0.34f, cy + s * 0.46f, cx + s * 0.16f, cy + s * 0.36f, cx + s * 0.12f, cy + s * 0.44f)
            moveTo(cx + s * 0.12f, cy - s * 0.10f)
            cubicTo(cx + s * 0.12f, cy + s * 0.22f, cx + s * 0.22f, cy + s * 0.40f, cx + s * 0.28f, cy + s * 0.48f)
        }, m)
        c.drawCircle(cx - s * 0.18f, cy - s * 0.32f, s * 0.05f, f)
        c.drawCircle(cx + s * 0.18f, cy - s * 0.32f, s * 0.05f, f)
        if (lvl >= 1) {
            c.drawRoundRect(RectF(cx - s * 0.42f, cy + s * 0.22f, cx + s * 0.42f, cy + s * 0.90f), s * 0.18f, s * 0.18f, m)
        }
        if (lvl >= 2) {
            for (y in listOf(0.05f, 0.18f, 0.31f)) {
                c.drawLine(cx - s * 0.08f, cy + s * y, cx + s * 0.08f, cy + s * y, d)
            }
            c.drawOval(RectF(cx - s * 0.72f, cy - s * 0.42f, cx - s * 0.36f, cy + s * 0.04f), d)
            c.drawOval(RectF(cx + s * 0.36f, cy - s * 0.42f, cx + s * 0.72f, cy + s * 0.04f), d)
        }
    }

    private fun drawRabbit(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        c.drawOval(RectF(cx - s * 0.32f, cy - s * 1.05f, cx - s * 0.08f, cy - s * 0.32f), m)
        c.drawOval(RectF(cx + s * 0.08f, cy - s * 1.05f, cx + s * 0.32f, cy - s * 0.32f), m)
        c.drawCircle(cx, cy - s * 0.12f, s * 0.42f, m)
        c.drawOval(RectF(cx - s * 0.42f, cy + s * 0.24f, cx + s * 0.42f, cy + s * 0.94f), m)
        c.drawCircle(cx - s * 0.16f, cy - s * 0.18f, s * 0.055f, f)
        c.drawCircle(cx + s * 0.16f, cy - s * 0.18f, s * 0.055f, f)
        c.drawCircle(cx, cy - s * 0.05f, s * 0.06f, m)
        c.drawCircle(cx + s * 0.46f, cy + s * 0.76f, s * 0.16f, m)
        if (lvl >= 1) {
            c.drawOval(RectF(cx - s * 0.26f, cy - s * 0.95f, cx - s * 0.14f, cy - s * 0.42f), d)
            c.drawOval(RectF(cx + s * 0.14f, cy - s * 0.95f, cx + s * 0.26f, cy - s * 0.42f), d)
        }
        if (lvl >= 2) {
            c.drawOval(RectF(cx - s * 0.22f, cy + s * 0.38f, cx + s * 0.22f, cy + s * 0.80f), d)
            c.drawLine(cx - s * 0.12f, cy - s * 0.01f, cx - s * 0.44f, cy - s * 0.04f, d)
            c.drawLine(cx + s * 0.12f, cy - s * 0.01f, cx + s * 0.44f, cy - s * 0.04f, d)
        }
    }

    private fun drawBird(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        c.drawOval(RectF(cx - s * 0.56f, cy - s * 0.32f, cx + s * 0.52f, cy + s * 0.48f), m)
        c.drawCircle(cx + s * 0.32f, cy - s * 0.22f, s * 0.30f, m)
        c.drawPath(Path().apply {
            moveTo(cx + s * 0.58f, cy - s * 0.24f)
            lineTo(cx + s * 0.90f, cy - s * 0.12f)
            lineTo(cx + s * 0.58f, cy)
            close()
        }, m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.52f, cy + s * 0.10f)
            lineTo(cx - s * 0.95f, cy - s * 0.16f)
            lineTo(cx - s * 0.86f, cy + s * 0.32f)
            close()
        }, m)
        c.drawCircle(cx + s * 0.38f, cy - s * 0.26f, s * 0.05f, f)
        c.drawOval(RectF(cx - s * 0.28f, cy - s * 0.06f, cx + s * 0.24f, cy + s * 0.32f), m)
        c.drawLine(cx - s * 0.10f, cy + s * 0.48f, cx - s * 0.10f, cy + s * 0.82f, m)
        c.drawLine(cx + s * 0.14f, cy + s * 0.48f, cx + s * 0.14f, cy + s * 0.82f, m)
        if (lvl >= 1) {
            c.drawLine(cx - s * 0.18f, cy + s * 0.12f, cx + s * 0.12f, cy + s * 0.12f, d)
            c.drawLine(cx - s * 0.12f, cy + s * 0.22f, cx + s * 0.10f, cy + s * 0.22f, d)
        }
        if (lvl >= 2) {
            c.drawLine(cx - s * 0.80f, cy + s * 0.78f, cx + s * 0.80f, cy + s * 0.78f, m)
        }
    }

    private fun drawDinosaur(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        c.drawOval(RectF(cx - s * 0.56f, cy - s * 0.05f, cx + s * 0.46f, cy + s * 0.62f), m)
        c.drawPath(Path().apply {
            moveTo(cx + s * 0.24f, cy + s * 0.06f)
            cubicTo(cx + s * 0.40f, cy - s * 0.55f, cx + s * 0.56f, cy - s * 0.72f, cx + s * 0.70f, cy - s * 0.60f)
        }, m)
        c.drawOval(RectF(cx + s * 0.34f, cy - s * 0.82f, cx + s * 0.88f, cy - s * 0.46f), m)
        c.drawCircle(cx + s * 0.62f, cy - s * 0.68f, s * 0.05f, f)
        // Tail
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.52f, cy + s * 0.22f)
            lineTo(cx - s * 0.96f, cy + s * 0.42f)
            lineTo(cx - s * 0.42f, cy + s * 0.50f)
        }, m)
        // Legs
        c.drawRoundRect(RectF(cx - s * 0.32f, cy + s * 0.50f, cx - s * 0.12f, cy + s * 0.94f), 10f, 10f, m)
        c.drawRoundRect(RectF(cx + s * 0.08f, cy + s * 0.50f, cx + s * 0.28f, cy + s * 0.94f), 10f, 10f, m)
        if (lvl >= 1) {
            for (i in 0..3) {
                val px = cx - s * 0.36f + i * s * 0.22f
                c.drawPath(Path().apply {
                    moveTo(px, cy - s * 0.02f)
                    lineTo(px + s * 0.08f, cy - s * 0.22f)
                    lineTo(px + s * 0.16f, cy - s * 0.02f)
                }, m)
            }
        }
        if (lvl >= 2) {
            c.drawCircle(cx - s * 0.18f, cy + s * 0.24f, s * 0.07f, d)
            c.drawCircle(cx + s * 0.06f, cy + s * 0.16f, s * 0.05f, d)
            c.drawCircle(cx + s * 0.18f, cy + s * 0.34f, s * 0.06f, d)
        }
    }

    private fun drawFish(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        c.drawOval(RectF(cx - s * 0.62f, cy - s * 0.42f, cx + s * 0.62f, cy + s * 0.42f), m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.58f, cy)
            lineTo(cx - s * 0.98f, cy - s * 0.36f)
            lineTo(cx - s * 0.98f, cy + s * 0.36f)
            close()
        }, m)
        c.drawCircle(cx + s * 0.30f, cy - s * 0.10f, s * 0.06f, f)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.18f, cy - s * 0.40f)
            lineTo(cx + s * 0.08f, cy - s * 0.68f)
            lineTo(cx + s * 0.24f, cy - s * 0.38f)
        }, m)
        if (lvl >= 1) {
            c.drawArc(RectF(cx + s * 0.06f, cy - s * 0.30f, cx + s * 0.28f, cy + s * 0.30f), 110f, 140f, false, d)
            c.drawCircle(cx + s * 0.78f, cy - s * 0.24f, s * 0.06f, d)
            c.drawCircle(cx + s * 0.88f, cy - s * 0.46f, s * 0.09f, d)
        }
        if (lvl >= 2) {
            for (r in 0..2) {
                for (col in 0..2) {
                    val sx = cx - s * 0.34f + col * s * 0.18f
                    val sy = cy - s * 0.16f + r * s * 0.16f
                    c.drawArc(RectF(sx, sy, sx + s * 0.14f, sy + s * 0.14f), 120f, 120f, false, d)
                }
            }
        }
    }

    private fun drawCar(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, racing: Boolean, m: Paint, d: Paint) {
        val bodyTop = if (racing) cy - s * 0.06f else cy - s * 0.14f
        c.drawRoundRect(RectF(cx - s * 0.92f, bodyTop, cx + s * 0.92f, cy + s * 0.34f), s * 0.14f, s * 0.14f, m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.52f, bodyTop)
            lineTo(cx - s * 0.28f, cy - s * (if (racing) 0.38f else 0.56f))
            lineTo(cx + s * 0.34f, cy - s * (if (racing) 0.38f else 0.56f))
            lineTo(cx + s * 0.62f, bodyTop)
        }, m)
        c.drawCircle(cx - s * 0.52f, cy + s * 0.36f, s * 0.22f, m)
        c.drawCircle(cx + s * 0.52f, cy + s * 0.36f, s * 0.22f, m)
        if (racing) {
            c.drawLine(cx - s * 0.88f, bodyTop, cx - s * 0.98f, bodyTop - s * 0.26f, m)
            c.drawLine(cx - s * 1.06f, bodyTop - s * 0.26f, cx - s * 0.78f, bodyTop - s * 0.26f, m)
        }
        if (lvl >= 1) {
            c.drawCircle(cx - s * 0.52f, cy + s * 0.36f, s * 0.10f, d)
            c.drawCircle(cx + s * 0.52f, cy + s * 0.36f, s * 0.10f, d)
            c.drawLine(cx + s * 0.04f, cy - s * (if (racing) 0.38f else 0.56f), cx + s * 0.04f, bodyTop, d)
        }
        if (lvl >= 2) {
            c.drawLine(cx - s * 0.86f, cy + s * 0.12f, cx + s * 0.86f, cy + s * 0.12f, d)
            c.drawOval(RectF(cx + s * 0.78f, bodyTop + s * 0.08f, cx + s * 0.94f, bodyTop + s * 0.22f), d)
        }
    }

    private fun drawBus(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRoundRect(RectF(cx - s * 0.96f, cy - s * 0.48f, cx + s * 0.96f, cy + s * 0.36f), s * 0.12f, s * 0.12f, m)
        val winCount = if (lvl == 0) 3 else 4
        val wStep = (s * 1.62f) / winCount
        for (i in 0 until winCount) {
            val l = cx - s * 0.82f + i * wStep + 8f
            c.drawRoundRect(RectF(l, cy - s * 0.32f, l + wStep - 16f, cy + s * 0.02f), 10f, 10f, d)
        }
        c.drawCircle(cx - s * 0.54f, cy + s * 0.38f, s * 0.20f, m)
        c.drawCircle(cx + s * 0.54f, cy + s * 0.38f, s * 0.20f, m)
        if (lvl >= 1) {
            c.drawLine(cx - s * 0.94f, cy + s * 0.16f, cx + s * 0.94f, cy + s * 0.16f, d)
        }
        if (lvl >= 2) {
            c.drawCircle(cx - s * 0.54f, cy + s * 0.38f, s * 0.09f, d)
            c.drawCircle(cx + s * 0.54f, cy + s * 0.38f, s * 0.09f, d)
            c.drawRect(RectF(cx + s * 0.72f, cy - s * 0.34f, cx + s * 0.90f, cy + s * 0.34f), d)
        }
    }

    private fun drawTruck(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRect(RectF(cx - s * 0.94f, cy - s * 0.44f, cx + s * 0.24f, cy + s * 0.32f), m)
        c.drawRoundRect(RectF(cx + s * 0.24f, cy - s * 0.14f, cx + s * 0.92f, cy + s * 0.32f), s * 0.08f, s * 0.08f, m)
        c.drawRect(RectF(cx + s * 0.38f, cy - s * 0.04f, cx + s * 0.78f, cy + s * 0.14f), d)
        c.drawCircle(cx - s * 0.56f, cy + s * 0.36f, s * 0.20f, m)
        c.drawCircle(cx + s * 0.56f, cy + s * 0.36f, s * 0.20f, m)
        if (lvl >= 1) {
            c.drawCircle(cx - s * 0.12f, cy + s * 0.36f, s * 0.20f, m)
        }
        if (lvl >= 2) {
            for (x in listOf(-0.62f, -0.32f, -0.02f)) {
                c.drawLine(cx + s * x, cy - s * 0.40f, cx + s * x, cy + s * 0.28f, d)
            }
        }
    }

    private fun drawTrain(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRoundRect(RectF(cx - s * 0.88f, cy - s * 0.12f, cx + s * 0.84f, cy + s * 0.34f), 14f, 14f, m)
        c.drawRect(RectF(cx - s * 0.84f, cy - s * 0.56f, cx - s * 0.26f, cy - s * 0.12f), m)
        c.drawRect(RectF(cx + s * 0.42f, cy - s * 0.48f, cx + s * 0.64f, cy - s * 0.12f), m)
        c.drawRect(RectF(cx - s * 0.72f, cy - s * 0.44f, cx - s * 0.38f, cy - s * 0.20f), d)
        for (wx in listOf(-0.56f, 0f, 0.52f)) {
            c.drawCircle(cx + s * wx, cy + s * 0.38f, s * 0.19f, m)
        }
        if (lvl >= 1) {
            c.drawCircle(cx + s * 0.54f, cy - s * 0.68f, s * 0.12f, d)
            c.drawCircle(cx + s * 0.34f, cy - s * 0.84f, s * 0.16f, d)
        }
        if (lvl >= 2) {
            c.drawLine(cx - s * 0.56f, cy + s * 0.38f, cx + s * 0.52f, cy + s * 0.38f, d)
            c.drawLine(cx - s * 1.0f, cy + s * 0.58f, cx + s * 1.0f, cy + s * 0.58f, m)
        }
    }

    private fun drawAirplane(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawOval(RectF(cx - s * 0.90f, cy - s * 0.18f, cx + s * 0.92f, cy + s * 0.20f), m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.18f, cy - s * 0.04f)
            lineTo(cx - s * 0.44f, cy - s * 0.74f)
            lineTo(cx + s * 0.06f, cy - s * 0.06f)
        }, m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.18f, cy + s * 0.08f)
            lineTo(cx - s * 0.44f, cy + s * 0.76f)
            lineTo(cx + s * 0.10f, cy + s * 0.12f)
        }, m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.80f, cy - s * 0.06f)
            lineTo(cx - s * 0.96f, cy - s * 0.42f)
            lineTo(cx - s * 0.62f, cy - s * 0.12f)
        }, m)
        if (lvl >= 1) {
            for (i in -2..2) {
                c.drawCircle(cx + i * s * 0.18f, cy, s * 0.045f, d)
            }
        }
        if (lvl >= 2) {
            c.drawOval(RectF(cx + s * 0.52f, cy - s * 0.10f, cx + s * 0.82f, cy + s * 0.08f), d)
        }
    }

    private fun drawHelicopter(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawOval(RectF(cx - s * 0.48f, cy - s * 0.28f, cx + s * 0.52f, cy + s * 0.34f), m)
        c.drawLine(cx - s * 0.46f, cy + s * 0.02f, cx - s * 0.96f, cy - s * 0.06f, m)
        c.drawLine(cx - s * 0.96f, cy - s * 0.28f, cx - s * 0.96f, cy + s * 0.14f, m)
        c.drawLine(cx + s * 0.02f, cy - s * 0.28f, cx + s * 0.02f, cy - s * 0.52f, m)
        c.drawLine(cx - s * 0.86f, cy - s * 0.52f, cx + s * 0.90f, cy - s * 0.52f, m)
        c.drawLine(cx - s * 0.42f, cy + s * 0.54f, cx + s * 0.48f, cy + s * 0.54f, m)
        c.drawLine(cx - s * 0.20f, cy + s * 0.32f, cx - s * 0.24f, cy + s * 0.54f, m)
        c.drawLine(cx + s * 0.24f, cy + s * 0.32f, cx + s * 0.28f, cy + s * 0.54f, m)
        if (lvl >= 1) {
            c.drawArc(RectF(cx - s * 0.02f, cy - s * 0.18f, cx + s * 0.44f, cy + s * 0.22f), -90f, 180f, true, d)
        }
        if (lvl >= 2) {
            c.drawCircle(cx - s * 0.96f, cy - s * 0.06f, s * 0.16f, d)
        }
    }

    private fun drawMotorcycle(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawCircle(cx - s * 0.62f, cy + s * 0.34f, s * 0.28f, m)
        c.drawCircle(cx + s * 0.62f, cy + s * 0.34f, s * 0.28f, m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.62f, cy + s * 0.34f)
            lineTo(cx - s * 0.18f, cy - s * 0.04f)
            lineTo(cx + s * 0.32f, cy - s * 0.04f)
            lineTo(cx + s * 0.62f, cy + s * 0.34f)
        }, m)
        c.drawLine(cx + s * 0.32f, cy - s * 0.04f, cx + s * 0.22f, cy - s * 0.38f, m)
        c.drawLine(cx + s * 0.12f, cy - s * 0.38f, cx + s * 0.42f, cy - s * 0.36f, m)
        if (lvl >= 1) {
            c.drawCircle(cx - s * 0.62f, cy + s * 0.34f, s * 0.13f, d)
            c.drawCircle(cx + s * 0.62f, cy + s * 0.34f, s * 0.13f, d)
        }
        if (lvl >= 2) {
            c.drawRoundRect(RectF(cx - s * 0.36f, cy - s * 0.20f, cx + s * 0.18f, cy - s * 0.04f), 10f, 10f, d)
        }
    }

    private fun drawRobot(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        c.drawRoundRect(RectF(cx - s * 0.36f, cy - s * 0.86f, cx + s * 0.36f, cy - s * 0.30f), 18f, 18f, m)
        c.drawLine(cx, cy - s * 0.86f, cx, cy - s * 1.06f, m)
        c.drawCircle(cx, cy - s * 1.12f, s * 0.07f, m)
        c.drawRoundRect(RectF(cx - s * 0.24f, cy - s * 0.68f, cx + s * 0.24f, cy - s * 0.48f), 10f, 10f, d)
        c.drawCircle(cx - s * 0.11f, cy - s * 0.58f, s * 0.05f, f)
        c.drawCircle(cx + s * 0.11f, cy - s * 0.58f, s * 0.05f, f)
        // Torso
        c.drawRoundRect(RectF(cx - s * 0.48f, cy - s * 0.22f, cx + s * 0.48f, cy + s * 0.48f), 20f, 20f, m)
        // Arms & legs
        c.drawRoundRect(RectF(cx - s * 0.78f, cy - s * 0.16f, cx - s * 0.52f, cy + s * 0.42f), 12f, 12f, m)
        c.drawRoundRect(RectF(cx + s * 0.52f, cy - s * 0.16f, cx + s * 0.78f, cy + s * 0.42f), 12f, 12f, m)
        c.drawRoundRect(RectF(cx - s * 0.34f, cy + s * 0.52f, cx - s * 0.10f, cy + s * 0.98f), 12f, 12f, m)
        c.drawRoundRect(RectF(cx + s * 0.10f, cy + s * 0.52f, cx + s * 0.34f, cy + s * 0.98f), 12f, 12f, m)
        if (lvl >= 1) {
            c.drawCircle(cx, cy + s * 0.10f, s * 0.16f, m)
        }
        if (lvl >= 2) {
            c.drawCircle(cx, cy + s * 0.10f, s * 0.08f, d)
            c.drawLine(cx - s * 0.32f, cy + s * 0.34f, cx + s * 0.32f, cy + s * 0.34f, d)
            c.drawLine(cx - s * 0.74f, cy + s * 0.14f, cx - s * 0.56f, cy + s * 0.14f, d)
            c.drawLine(cx + s * 0.56f, cy + s * 0.14f, cx + s * 0.74f, cy + s * 0.14f, d)
        }
    }

    private fun drawTractor(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawCircle(cx - s * 0.44f, cy + s * 0.28f, s * 0.40f, m)
        c.drawCircle(cx + s * 0.54f, cy + s * 0.46f, s * 0.22f, m)
        c.drawRect(RectF(cx - s * 0.60f, cy - s * 0.54f, cx + s * 0.04f, cy + s * 0.06f), m)
        c.drawRoundRect(RectF(cx + s * 0.04f, cy - s * 0.14f, cx + s * 0.78f, cy + s * 0.28f), 12f, 12f, m)
        c.drawRect(RectF(cx + s * 0.44f, cy - s * 0.56f, cx + s * 0.56f, cy - s * 0.14f), m)
        if (lvl >= 1) {
            c.drawCircle(cx - s * 0.44f, cy + s * 0.28f, s * 0.18f, d)
            c.drawCircle(cx + s * 0.54f, cy + s * 0.46f, s * 0.09f, d)
        }
        if (lvl >= 2) {
            c.drawRect(RectF(cx - s * 0.48f, cy - s * 0.42f, cx - s * 0.08f, cy - s * 0.08f), d)
        }
    }

    private fun drawCrane(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRect(RectF(cx - s * 0.46f, cy - s * 0.66f, cx - s * 0.18f, cy + s * 0.88f), m)
        c.drawRect(RectF(cx - s * 0.66f, cy - s * 0.66f, cx + s * 0.86f, cy - s * 0.48f), m)
        c.drawLine(cx + s * 0.62f, cy - s * 0.48f, cx + s * 0.62f, cy + s * 0.24f, m)
        c.drawArc(RectF(cx + s * 0.50f, cy + s * 0.24f, cx + s * 0.74f, cy + s * 0.50f), -60f, 240f, false, m)
        c.drawRect(RectF(cx - s * 0.68f, cy + s * 0.88f, cx + s * 0.04f, cy + s * 0.98f), m)
        if (lvl >= 1) {
            var y = cy - s * 0.58f
            while (y < cy + s * 0.82f) {
                c.drawLine(cx - s * 0.46f, y, cx - s * 0.18f, y + s * 0.20f, d)
                y += s * 0.22f
            }
        }
        if (lvl >= 2) {
            var x = cx - s * 0.58f
            while (x < cx + s * 0.78f) {
                c.drawLine(x, cy - s * 0.66f, x + s * 0.16f, cy - s * 0.48f, d)
                x += s * 0.20f
            }
        }
    }

    private fun drawExcavator(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRoundRect(RectF(cx - s * 0.78f, cy + s * 0.30f, cx + s * 0.34f, cy + s * 0.64f), s * 0.16f, s * 0.16f, m)
        c.drawRoundRect(RectF(cx - s * 0.68f, cy - s * 0.26f, cx + s * 0.14f, cy + s * 0.28f), 14f, 14f, m)
        c.drawLine(cx + s * 0.10f, cy - s * 0.06f, cx + s * 0.48f, cy - s * 0.60f, m)
        c.drawLine(cx + s * 0.48f, cy - s * 0.60f, cx + s * 0.82f, cy - s * 0.06f, m)
        c.drawArc(RectF(cx + s * 0.58f, cy - s * 0.04f, cx + s * 0.98f, cy + s * 0.34f), -10f, 190f, false, m)
        if (lvl >= 1) {
            for (wx in listOf(-0.56f, -0.22f, 0.12f)) c.drawCircle(cx + s * wx, cy + s * 0.47f, s * 0.10f, d)
        }
        if (lvl >= 2) {
            c.drawRect(RectF(cx - s * 0.34f, cy - s * 0.16f, cx + s * 0.04f, cy + s * 0.12f), d)
        }
    }

    private fun drawTree(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRect(RectF(cx - s * 0.16f, cy + s * 0.12f, cx + s * 0.16f, cy + s * 0.94f), m)
        c.drawCircle(cx, cy - s * 0.28f, s * 0.44f, m)
        c.drawCircle(cx - s * 0.38f, cy - s * 0.04f, s * 0.32f, m)
        c.drawCircle(cx + s * 0.38f, cy - s * 0.04f, s * 0.32f, m)
        if (lvl >= 1) {
            c.drawCircle(cx - s * 0.24f, cy - s * 0.26f, s * 0.06f, d)
            c.drawCircle(cx + s * 0.20f, cy - s * 0.14f, s * 0.06f, d)
            c.drawCircle(cx + s * 0.02f, cy - s * 0.46f, s * 0.06f, d)
        }
        if (lvl >= 2) {
            c.drawLine(cx - s * 0.84f, cy + s * 0.94f, cx + s * 0.84f, cy + s * 0.94f, m)
            c.drawArc(RectF(cx - s * 0.26f, cy + s * 0.32f, cx + s * 0.26f, cy + s * 0.72f), 140f, 80f, false, d)
        }
    }

    private fun drawFlower(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        val petals = if (lvl == 0) 6 else 8
        for (i in 0 until petals) {
            val ang = i * (2 * PI / petals)
            val px = cx + (cos(ang) * s * 0.38f).toFloat()
            val py = cy - s * 0.24f + (sin(ang) * s * 0.38f).toFloat()
            c.drawCircle(px, py, s * 0.22f, m)
        }
        c.drawCircle(cx, cy - s * 0.24f, s * 0.22f, m)
        c.drawLine(cx, cy + s * 0.20f, cx, cy + s * 0.96f, m)
        c.drawOval(RectF(cx + s * 0.02f, cy + s * 0.46f, cx + s * 0.48f, cy + s * 0.68f), m)
        if (lvl >= 1) {
            c.drawOval(RectF(cx - s * 0.48f, cy + s * 0.54f, cx - s * 0.02f, cy + s * 0.76f), m)
        }
        if (lvl >= 2) {
            c.drawCircle(cx - s * 0.08f, cy - s * 0.28f, s * 0.04f, d)
            c.drawCircle(cx + s * 0.08f, cy - s * 0.28f, s * 0.04f, d)
            c.drawArc(RectF(cx - s * 0.10f, cy - s * 0.26f, cx + s * 0.10f, cy - s * 0.14f), 0f, 180f, false, d)
        }
    }

    private fun drawMountains(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.96f, cy + s * 0.62f)
            lineTo(cx - s * 0.34f, cy - s * 0.46f)
            lineTo(cx + s * 0.28f, cy + s * 0.62f)
            close()
        }, m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.10f, cy + s * 0.62f)
            lineTo(cx + s * 0.44f, cy - s * 0.24f)
            lineTo(cx + s * 0.96f, cy + s * 0.62f)
            close()
        }, m)
        c.drawCircle(cx + s * 0.52f, cy - s * 0.66f, s * 0.20f, m)
        if (lvl >= 1) {
            c.drawLine(cx - s * 0.56f, cy - s * 0.06f, cx - s * 0.12f, cy - s * 0.06f, d)
            c.drawLine(cx + s * 0.28f, cy + s * 0.06f, cx + s * 0.60f, cy + s * 0.06f, d)
        }
        if (lvl >= 2) {
            for (i in 0..7) {
                val a = i * PI / 4
                c.drawLine(
                    cx + s * 0.52f + (cos(a) * s * 0.26f).toFloat(),
                    cy - s * 0.66f + (sin(a) * s * 0.26f).toFloat(),
                    cx + s * 0.52f + (cos(a) * s * 0.36f).toFloat(),
                    cy - s * 0.66f + (sin(a) * s * 0.36f).toFloat(),
                    d
                )
            }
        }
    }

    private fun drawOcean(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        val rows = if (lvl == 0) 3 else 5
        for (r in 0 until rows) {
            val y = cy - s * 0.36f + r * s * 0.28f
            val p = Path().apply {
                moveTo(cx - s * 0.94f, y)
                var x = cx - s * 0.94f
                while (x < cx + s * 0.80f) {
                    quadTo(x + s * 0.22f, y - s * 0.22f, x + s * 0.44f, y)
                    x += s * 0.44f
                }
            }
            c.drawPath(p, if (r % 2 == 0) m else d)
        }
        c.drawCircle(cx, cy - s * 0.68f, s * 0.22f, m)
    }

    private fun drawDragon(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        c.drawOval(RectF(cx - s * 0.44f, cy - s * 0.14f, cx + s * 0.44f, cy + s * 0.64f), m)
        c.drawCircle(cx + s * 0.28f, cy - s * 0.46f, s * 0.28f, m)
        c.drawPath(Path().apply {
            moveTo(cx + s * 0.18f, cy - s * 0.72f); lineTo(cx + s * 0.08f, cy - s * 0.96f); lineTo(cx + s * 0.30f, cy - s * 0.74f)
            moveTo(cx + s * 0.38f, cy - s * 0.72f); lineTo(cx + s * 0.48f, cy - s * 0.96f); lineTo(cx + s * 0.48f, cy - s * 0.66f)
        }, m)
        c.drawCircle(cx + s * 0.38f, cy - s * 0.48f, s * 0.05f, f)
        // Wing
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.18f, cy - s * 0.02f)
            lineTo(cx - s * 0.92f, cy - s * 0.62f)
            lineTo(cx - s * 0.80f, cy + s * 0.18f)
            close()
        }, m)
        // Tail
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.40f, cy + s * 0.44f)
            quadTo(cx - s * 0.88f, cy + s * 0.76f, cx - s * 0.74f, cy + s * 0.92f)
        }, m)
        if (lvl >= 1) {
            c.drawPath(Path().apply {
                moveTo(cx - s * 0.50f, cy - s * 0.16f)
                lineTo(cx - s * 0.78f, cy + s * 0.12f)
            }, d)
            c.drawOval(RectF(cx - s * 0.24f, cy + s * 0.62f, cx - s * 0.02f, cy + s * 0.88f), m)
            c.drawOval(RectF(cx + s * 0.08f, cy + s * 0.62f, cx + s * 0.30f, cy + s * 0.88f), m)
        }
        if (lvl >= 2) {
            c.drawPath(Path().apply {
                moveTo(cx + s * 0.56f, cy - s * 0.46f)
                lineTo(cx + s * 0.96f, cy - s * 0.60f)
                lineTo(cx + s * 0.84f, cy - s * 0.42f)
                lineTo(cx + s * 0.98f, cy - s * 0.28f)
                lineTo(cx + s * 0.56f, cy - s * 0.36f)
            }, d)
        }
    }

    private fun drawUnicorn(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint, f: Paint) {
        c.drawCircle(cx, cy - s * 0.16f, s * 0.40f, m)
        // Magic Horn
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.10f, cy - s * 0.54f)
            lineTo(cx, cy - s * 1.10f)
            lineTo(cx + s * 0.10f, cy - s * 0.54f)
            close()
        }, m)
        c.drawOval(RectF(cx - s * 0.36f, cy + s * 0.24f, cx + s * 0.36f, cy + s * 0.90f), m)
        c.drawCircle(cx - s * 0.16f, cy - s * 0.22f, s * 0.055f, f)
        c.drawCircle(cx + s * 0.16f, cy - s * 0.22f, s * 0.055f, f)
        if (lvl >= 1) {
            c.drawLine(cx - s * 0.06f, cy - s * 0.72f, cx + s * 0.06f, cy - s * 0.72f, d)
            c.drawLine(cx - s * 0.04f, cy - s * 0.88f, cx + s * 0.04f, cy - s * 0.88f, d)
            c.drawPath(Path().apply {
                moveTo(cx + s * 0.36f, cy - s * 0.28f)
                cubicTo(cx + s * 0.78f, cy - s * 0.10f, cx + s * 0.70f, cy + s * 0.44f, cx + s * 0.40f, cy + s * 0.62f)
            }, m)
        }
        if (lvl >= 2) {
            c.drawCircle(cx - s * 0.64f, cy - s * 0.66f, s * 0.07f, d)
            c.drawCircle(cx + s * 0.68f, cy - s * 0.56f, s * 0.09f, d)
        }
    }

    private fun drawMagicPortal(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawCircle(cx, cy, s * 0.86f, m)
        c.drawCircle(cx, cy, s * 0.60f, d)
        c.drawCircle(cx, cy, s * 0.32f, m)
        val star = Path()
        for (i in 0..9) {
            val a = i * PI / 5 - PI / 2
            val r = if (i % 2 == 0) s * 0.52f else s * 0.22f
            val x = cx + (cos(a) * r).toFloat()
            val y = cy + (sin(a) * r).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        c.drawPath(star, m)
        if (lvl >= 1) {
            for (i in 0 until (if (lvl == 1) 4 else 8)) {
                val a = i * (2 * PI / (if (lvl == 1) 4 else 8))
                c.drawCircle(cx + (cos(a) * s * 0.73f).toFloat(), cy + (sin(a) * s * 0.73f).toFloat(), s * 0.06f, d)
            }
        }
    }

    private fun drawHouse(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRect(RectF(cx - s * 0.68f, cy - s * 0.14f, cx + s * 0.68f, cy + s * 0.84f), m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.84f, cy - s * 0.14f)
            lineTo(cx, cy - s * 0.86f)
            lineTo(cx + s * 0.84f, cy - s * 0.14f)
            close()
        }, m)
        c.drawRect(RectF(cx - s * 0.16f, cy + s * 0.32f, cx + s * 0.16f, cy + s * 0.84f), m)
        c.drawRect(RectF(cx - s * 0.52f, cy + s * 0.06f, cx - s * 0.26f, cy + s * 0.34f), d)
        c.drawRect(RectF(cx + s * 0.26f, cy + s * 0.06f, cx + s * 0.52f, cy + s * 0.34f), d)
        if (lvl >= 1) {
            c.drawRect(RectF(cx + s * 0.30f, cy - s * 0.76f, cx + s * 0.50f, cy - s * 0.34f), m)
        }
        if (lvl >= 2) {
            c.drawLine(cx - s * 0.39f, cy + s * 0.06f, cx - s * 0.39f, cy + s * 0.34f, d)
            c.drawLine(cx + s * 0.39f, cy + s * 0.06f, cx + s * 0.39f, cy + s * 0.34f, d)
            c.drawCircle(cx + s * 0.10f, cy + s * 0.58f, s * 0.03f, d)
        }
    }

    private fun drawCastle(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRect(RectF(cx - s * 0.42f, cy - s * 0.16f, cx + s * 0.42f, cy + s * 0.86f), m)
        c.drawRect(RectF(cx - s * 0.80f, cy - s * 0.48f, cx - s * 0.42f, cy + s * 0.86f), m)
        c.drawRect(RectF(cx + s * 0.42f, cy - s * 0.48f, cx + s * 0.80f, cy + s * 0.86f), m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.86f, cy - s * 0.48f); lineTo(cx - s * 0.61f, cy - s * 0.94f); lineTo(cx - s * 0.36f, cy - s * 0.48f); close()
            moveTo(cx + s * 0.36f, cy - s * 0.48f); lineTo(cx + s * 0.61f, cy - s * 0.94f); lineTo(cx + s * 0.86f, cy - s * 0.48f); close()
        }, m)
        c.drawArc(RectF(cx - s * 0.22f, cy + s * 0.36f, cx + s * 0.22f, cy + s * 1.12f), 180f, 180f, false, m)
        if (lvl >= 1) {
            c.drawLine(cx - s * 0.61f, cy - s * 0.94f, cx - s * 0.61f, cy - s * 1.18f, d)
            c.drawPath(Path().apply {
                moveTo(cx - s * 0.61f, cy - s * 1.18f); lineTo(cx - s * 0.34f, cy - s * 1.08f); lineTo(cx - s * 0.61f, cy - s * 0.98f)
            }, d)
        }
        if (lvl >= 2) {
            for (x in listOf(-0.28f, -0.06f, 0.16f)) {
                c.drawRect(RectF(cx + s * x, cy - s * 0.28f, cx + s * (x + 0.12f), cy - s * 0.16f), d)
            }
        }
    }

    private fun drawBridge(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawLine(cx - s * 0.98f, cy + s * 0.26f, cx + s * 0.98f, cy + s * 0.26f, m)
        c.drawLine(cx - s * 0.46f, cy - s * 0.56f, cx - s * 0.46f, cy + s * 0.72f, m)
        c.drawLine(cx + s * 0.46f, cy - s * 0.56f, cx + s * 0.46f, cy + s * 0.72f, m)
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.98f, cy + s * 0.26f)
            quadTo(cx - s * 0.72f, cy + s * 0.04f, cx - s * 0.46f, cy - s * 0.50f)
            quadTo(cx, cy + s * 0.16f, cx + s * 0.46f, cy - s * 0.50f)
            quadTo(cx + s * 0.72f, cy + s * 0.04f, cx + s * 0.98f, cy + s * 0.26f)
        }, m)
        if (lvl >= 1) {
            for (i in -3..3) {
                val x = cx + i * s * 0.14f
                c.drawLine(x, cy - s * 0.16f, x, cy + s * 0.26f, d)
            }
        }
        if (lvl >= 2) {
            c.drawLine(cx - s * 0.98f, cy + s * 0.72f, cx + s * 0.98f, cy + s * 0.72f, d)
        }
    }

    private fun drawCity(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRect(RectF(cx - s * 0.88f, cy - s * 0.10f, cx - s * 0.40f, cy + s * 0.88f), m)
        c.drawRect(RectF(cx - s * 0.34f, cy - s * 0.72f, cx + s * 0.26f, cy + s * 0.88f), m)
        c.drawRect(RectF(cx + s * 0.32f, cy - s * 0.36f, cx + s * 0.88f, cy + s * 0.88f), m)
        c.drawArc(RectF(cx - s * 0.24f, cy - s * 0.96f, cx + s * 0.16f, cy - s * 0.50f), 180f, 180f, false, m)
        if (lvl >= 1) {
            for (r in 0..3) {
                val y = cy - s * 0.52f + r * s * 0.30f
                c.drawLine(cx - s * 0.22f, y, cx + s * 0.14f, y, d)
            }
        }
        if (lvl >= 2) {
            c.drawLine(cx - s * 0.40f, cy + s * 0.18f, cx - s * 0.34f, cy + s * 0.18f, m)
            c.drawLine(cx + s * 0.26f, cy + s * 0.04f, cx + s * 0.32f, cy + s * 0.04f, m)
        }
    }

    private fun drawApple(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawCircle(cx - s * 0.22f, cy + s * 0.08f, s * 0.44f, m)
        c.drawCircle(cx + s * 0.22f, cy + s * 0.08f, s * 0.44f, m)
        c.drawPath(Path().apply {
            moveTo(cx, cy - s * 0.30f)
            quadTo(cx + s * 0.06f, cy - s * 0.72f, cx + s * 0.18f, cy - s * 0.80f)
        }, m)
        c.drawOval(RectF(cx + s * 0.08f, cy - s * 0.66f, cx + s * 0.52f, cy - s * 0.42f), m)
        if (lvl >= 1) {
            c.drawLine(cx + s * 0.12f, cy - s * 0.54f, cx + s * 0.48f, cy - s * 0.54f, d)
        }
        if (lvl >= 2) {
            c.drawArc(RectF(cx - s * 0.44f, cy - s * 0.16f, cx - s * 0.12f, cy + s * 0.22f), 140f, 90f, false, d)
        }
    }

    private fun drawBanana(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.68f, cy - s * 0.38f)
            cubicTo(cx - s * 0.78f, cy + s * 0.54f, cx + s * 0.22f, cy + s * 0.82f, cx + s * 0.74f, cy + s * 0.16f)
            cubicTo(cx + s * 0.20f, cy + s * 0.40f, cx - s * 0.38f, cy + s * 0.18f, cx - s * 0.48f, cy - s * 0.42f)
            close()
        }, m)
        if (lvl >= 1) {
            c.drawRect(RectF(cx - s * 0.68f, cy - s * 0.56f, cx - s * 0.48f, cy - s * 0.38f), d)
        }
        if (lvl >= 2) {
            c.drawPath(Path().apply {
                moveTo(cx - s * 0.52f, cy - s * 0.10f)
                cubicTo(cx - s * 0.24f, cy + s * 0.42f, cx + s * 0.24f, cy + s * 0.56f, cx + s * 0.66f, cy + s * 0.20f)
            }, d)
        }
    }

    private fun drawCake(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawRoundRect(RectF(cx - s * 0.72f, cy + s * 0.10f, cx + s * 0.72f, cy + s * 0.76f), 16f, 16f, m)
        c.drawRoundRect(RectF(cx - s * 0.48f, cy - s * 0.36f, cx + s * 0.48f, cy + s * 0.10f), 14f, 14f, m)
        for (x in listOf(-0.22f, 0f, 0.22f)) {
            c.drawRect(RectF(cx + s * x - 8f, cy - s * 0.68f, cx + s * x + 8f, cy - s * 0.36f), m)
            c.drawOval(RectF(cx + s * x - 10f, cy - s * 0.88f, cx + s * x + 10f, cy - s * 0.68f), d)
        }
        if (lvl >= 1) {
            c.drawLine(cx - s * 0.70f, cy + s * 0.36f, cx + s * 0.70f, cy + s * 0.36f, d)
        }
        if (lvl >= 2) {
            for (i in -3..3) {
                c.drawCircle(cx + i * s * 0.18f, cy + s * 0.56f, s * 0.045f, d)
            }
        }
    }

    private fun drawCupcake(c: Canvas, cx: Float, cy: Float, s: Float, lvl: Int, m: Paint, d: Paint) {
        c.drawPath(Path().apply {
            moveTo(cx - s * 0.56f, cy + s * 0.14f)
            lineTo(cx - s * 0.40f, cy + s * 0.86f)
            lineTo(cx + s * 0.40f, cy + s * 0.86f)
            lineTo(cx + s * 0.56f, cy + s * 0.14f)
            close()
        }, m)
        c.drawOval(RectF(cx - s * 0.64f, cy - s * 0.18f, cx + s * 0.64f, cy + s * 0.24f), m)
        c.drawOval(RectF(cx - s * 0.46f, cy - s * 0.48f, cx + s * 0.46f, cy - s * 0.08f), m)
        c.drawCircle(cx, cy - s * 0.64f, s * 0.16f, m)
        if (lvl >= 1) {
            for (x in listOf(-0.24f, 0f, 0.24f)) {
                c.drawLine(cx + s * x, cy + s * 0.16f, cx + s * x * 0.72f, cy + s * 0.84f, d)
            }
        }
        if (lvl >= 2) {
            c.drawCircle(cx - s * 0.24f, cy - s * 0.28f, s * 0.04f, d)
            c.drawCircle(cx + s * 0.22f, cy - s * 0.22f, s * 0.04f, d)
            c.drawCircle(cx + s * 0.06f, cy - s * 0.04f, s * 0.04f, d)
        }
    }
}
