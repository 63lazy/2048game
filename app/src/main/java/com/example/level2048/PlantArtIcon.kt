package com.example.level2048

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private object PlantPalette {
    val Outline = Color(0xFF4A3F35)
    val SageGreen = Color(0xFF7A9E7E)
    val SproutGreen = Color(0xFF93BA89)
    val DeepPine = Color(0xFF4E7A5B)
    val Terracotta = Color(0xFFC97B63)
    val SoftTerracotta = Color(0xFFE39C89)
    val AmberGold = Color(0xFFD49B35)
    val WarmYellow = Color(0xFFF3C853)
    val CreamWhite = Color(0xFFFFFBF4)
    val CherryPink = Color(0xFFE89BAE)
    val PaleBlossom = Color(0xFFF8CFD9)
    val WoodBrown = Color(0xFF8E6747)
    val LightWood = Color(0xFFB38660)
    val GlowGold = Color(0xFFFFE484)
}

private class CanvasMetrics(val u: Float, val ox: Float, val oy: Float) {
    fun pt(nx: Float, ny: Float): Offset = Offset(ox + nx * u, oy + ny * u)
}

@Composable
fun PlantArtIcon(
    value: Int,
    modifier: Modifier = Modifier,
    alpha: Float = 1f
) {
    Canvas(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
        }
    ) {
        val u = min(size.width, size.height)
        val ox = (size.width - u) * 0.5f
        val oy = (size.height - u) * 0.5f
        val sw = (u * 0.042f).coerceAtLeast(1.1f)
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val m = CanvasMetrics(u, ox, oy)

        when (value) {
            2 -> drawSeed(m, stroke)
            4 -> drawSprout(m, stroke)
            8 -> drawClover(m, stroke)
            16 -> drawLilyOfTheValley(m, stroke)
            32 -> drawDaisy(m, stroke)
            64 -> drawSunflower(m, stroke)
            128 -> drawCamellia(m, stroke)
            256 -> drawCherryBranch(m, stroke)
            512 -> drawGinkgo(m, stroke)
            1024 -> drawPineBonsai(m, stroke)
            2048 -> drawTreeOfLight(m, stroke)
            else -> drawSprout(m, stroke)
        }
    }
}

private fun DrawScope.drawSeed(m: CanvasMetrics, stroke: Stroke) {
    // Tiny sprouting tip peeking out of top crack
    val tip = Path().apply {
        val p0 = m.pt(0.51f, 0.34f)
        val p1 = m.pt(0.64f, 0.16f)
        val p2 = m.pt(0.71f, 0.27f)
        val c1 = m.pt(0.52f, 0.18f)
        val c2 = m.pt(0.67f, 0.30f)
        val c3 = m.pt(0.58f, 0.34f)
        moveTo(p0.x, p0.y)
        quadraticBezierTo(c1.x, c1.y, p1.x, p1.y)
        quadraticBezierTo(c2.x, c2.y, p2.x, p2.y)
        quadraticBezierTo(c3.x, c3.y, p0.x, p0.y)
        close()
    }
    drawPath(tip, PlantPalette.SproutGreen)
    drawPath(tip, PlantPalette.Outline, style = stroke)

    // Plump brown seed body
    val seed = Path().apply {
        val top = m.pt(0.50f, 0.31f)
        val c1 = m.pt(0.76f, 0.42f)
        val c2 = m.pt(0.77f, 0.84f)
        val bot = m.pt(0.50f, 0.86f)
        val c3 = m.pt(0.23f, 0.84f)
        val c4 = m.pt(0.24f, 0.42f)
        moveTo(top.x, top.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, bot.x, bot.y)
        cubicTo(c3.x, c3.y, c4.x, c4.y, top.x, top.y)
        close()
    }
    drawPath(seed, PlantPalette.WoodBrown)
    drawArc(
        color = PlantPalette.LightWood,
        startAngle = 205f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = m.pt(0.32f, 0.42f),
        size = Size(0.32f * m.u, 0.34f * m.u),
        style = Stroke(width = stroke.width * 1.15f, cap = StrokeCap.Round)
    )
    drawPath(seed, PlantPalette.Outline, style = stroke)

    // Seed crack at crown
    val crack = Path().apply {
        val k1 = m.pt(0.46f, 0.34f)
        val k2 = m.pt(0.51f, 0.43f)
        val k3 = m.pt(0.56f, 0.36f)
        moveTo(k1.x, k1.y)
        lineTo(k2.x, k2.y)
        lineTo(k3.x, k3.y)
    }
    drawPath(crack, PlantPalette.Outline, style = stroke)
}

private fun DrawScope.drawSprout(m: CanvasMetrics, stroke: Stroke) {
    drawLine(
        color = PlantPalette.WoodBrown,
        start = m.pt(0.30f, 0.85f),
        end = m.pt(0.70f, 0.85f),
        strokeWidth = stroke.width * 1.4f,
        cap = StrokeCap.Round
    )

    val stem = Path().apply {
        val p0 = m.pt(0.50f, 0.84f)
        val c1 = m.pt(0.47f, 0.62f)
        val p1 = m.pt(0.50f, 0.46f)
        moveTo(p0.x, p0.y)
        quadraticBezierTo(c1.x, c1.y, p1.x, p1.y)
    }
    drawPath(stem, PlantPalette.Outline, style = Stroke(width = stroke.width * 1.2f, cap = StrokeCap.Round))

    val leftLeaf = Path().apply {
        val base = m.pt(0.50f, 0.48f)
        val c1 = m.pt(0.28f, 0.47f)
        val c2 = m.pt(0.18f, 0.28f)
        val tip = m.pt(0.21f, 0.22f)
        val c3 = m.pt(0.34f, 0.19f)
        val c4 = m.pt(0.48f, 0.32f)
        moveTo(base.x, base.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, tip.x, tip.y)
        cubicTo(c3.x, c3.y, c4.x, c4.y, base.x, base.y)
        close()
    }
    drawPath(leftLeaf, PlantPalette.SproutGreen)
    drawPath(leftLeaf, PlantPalette.Outline, style = stroke)
    drawLine(PlantPalette.Outline, m.pt(0.46f, 0.44f), m.pt(0.28f, 0.29f), strokeWidth = stroke.width * 0.7f, cap = StrokeCap.Round)

    val rightLeaf = Path().apply {
        val base = m.pt(0.50f, 0.48f)
        val c1 = m.pt(0.72f, 0.45f)
        val c2 = m.pt(0.82f, 0.25f)
        val tip = m.pt(0.79f, 0.19f)
        val c3 = m.pt(0.65f, 0.17f)
        val c4 = m.pt(0.52f, 0.31f)
        moveTo(base.x, base.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, tip.x, tip.y)
        cubicTo(c3.x, c3.y, c4.x, c4.y, base.x, base.y)
        close()
    }
    drawPath(rightLeaf, PlantPalette.SageGreen)
    drawPath(rightLeaf, PlantPalette.Outline, style = stroke)
    drawLine(PlantPalette.Outline, m.pt(0.54f, 0.44f), m.pt(0.71f, 0.27f), strokeWidth = stroke.width * 0.7f, cap = StrokeCap.Round)
}

private fun DrawScope.drawClover(m: CanvasMetrics, stroke: Stroke) {
    val u = m.u
    val stem = Path().apply {
        val p0 = m.pt(0.52f, 0.88f)
        val c1 = m.pt(0.46f, 0.68f)
        val p1 = m.pt(0.50f, 0.48f)
        moveTo(p0.x, p0.y)
        quadraticBezierTo(c1.x, c1.y, p1.x, p1.y)
    }
    drawPath(stem, PlantPalette.Outline, style = Stroke(width = stroke.width * 1.15f, cap = StrokeCap.Round))

    val center = m.pt(0.50f, 0.46f)
    val angles = floatArrayOf(-90f, 155f, 25f)
    val colors = listOf(PlantPalette.SproutGreen, PlantPalette.SageGreen, PlantPalette.SproutGreen)
    for (i in angles.indices) {
        rotate(degrees = angles[i] + 90f, pivot = center) {
            val lobe = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x - 0.18f * u, center.y - 0.08f * u,
                    center.x - 0.20f * u, center.y - 0.32f * u,
                    center.x - 0.04f * u, center.y - 0.30f * u
                )
                lineTo(center.x, center.y - 0.24f * u)
                lineTo(center.x + 0.04f * u, center.y - 0.30f * u)
                cubicTo(
                    center.x + 0.20f * u, center.y - 0.32f * u,
                    center.x + 0.18f * u, center.y - 0.08f * u,
                    center.x, center.y
                )
                close()
            }
            drawPath(lobe, colors[i])
            drawPath(lobe, PlantPalette.Outline, style = stroke)
        }
    }
}

private fun DrawScope.drawLilyOfTheValley(m: CanvasMetrics, stroke: Stroke) {
    val u = m.u
    val leaf = Path().apply {
        val base = m.pt(0.38f, 0.86f)
        val c1 = m.pt(0.14f, 0.65f)
        val c2 = m.pt(0.16f, 0.26f)
        val tip = m.pt(0.31f, 0.18f)
        val c3 = m.pt(0.44f, 0.32f)
        val c4 = m.pt(0.47f, 0.64f)
        moveTo(base.x, base.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, tip.x, tip.y)
        cubicTo(c3.x, c3.y, c4.x, c4.y, base.x, base.y)
        close()
    }
    drawPath(leaf, PlantPalette.SageGreen)
    drawPath(leaf, PlantPalette.Outline, style = stroke)

    val stem = Path().apply {
        val p0 = m.pt(0.40f, 0.86f)
        val c1 = m.pt(0.36f, 0.36f)
        val c2 = m.pt(0.56f, 0.16f)
        val p1 = m.pt(0.76f, 0.27f)
        moveTo(p0.x, p0.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, p1.x, p1.y)
    }
    drawPath(stem, PlantPalette.Outline, style = Stroke(width = stroke.width * 1.1f, cap = StrokeCap.Round))

    fun drawBell(attach: Offset, bellTop: Offset, bellSize: Float) {
        drawLine(PlantPalette.Outline, attach, bellTop, strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
        val bell = Path().apply {
            moveTo(bellTop.x, bellTop.y)
            cubicTo(
                bellTop.x - bellSize * 0.55f, bellTop.y + bellSize * 0.12f,
                bellTop.x - bellSize * 0.65f, bellTop.y + bellSize * 0.72f,
                bellTop.x - bellSize * 0.52f, bellTop.y + bellSize * 0.96f
            )
            quadraticBezierTo(bellTop.x - bellSize * 0.26f, bellTop.y + bellSize * 0.80f, bellTop.x, bellTop.y + bellSize * 0.98f)
            quadraticBezierTo(bellTop.x + bellSize * 0.26f, bellTop.y + bellSize * 0.80f, bellTop.x + bellSize * 0.52f, bellTop.y + bellSize * 0.96f)
            cubicTo(
                bellTop.x + bellSize * 0.65f, bellTop.y + bellSize * 0.72f,
                bellTop.x + bellSize * 0.55f, bellTop.y + bellSize * 0.12f,
                bellTop.x, bellTop.y
            )
            close()
        }
        drawPath(bell, PlantPalette.CreamWhite)
        drawPath(bell, PlantPalette.Outline, style = stroke)
    }

    drawBell(m.pt(0.55f, 0.27f), m.pt(0.54f, 0.40f), 0.19f * u)
    drawBell(m.pt(0.74f, 0.26f), m.pt(0.75f, 0.37f), 0.17f * u)
}

private fun DrawScope.drawDaisy(m: CanvasMetrics, stroke: Stroke) {
    val u = m.u
    drawLine(PlantPalette.Outline, m.pt(0.50f, 0.88f), m.pt(0.50f, 0.45f), strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
    val sideLeaf = Path().apply {
        val b = m.pt(0.50f, 0.76f)
        val c1 = m.pt(0.66f, 0.73f)
        val tip = m.pt(0.73f, 0.63f)
        val c2 = m.pt(0.58f, 0.63f)
        moveTo(b.x, b.y)
        quadraticBezierTo(c1.x, c1.y, tip.x, tip.y)
        quadraticBezierTo(c2.x, c2.y, b.x, b.y)
        close()
    }
    drawPath(sideLeaf, PlantPalette.SageGreen)
    drawPath(sideLeaf, PlantPalette.Outline, style = stroke)

    val center = m.pt(0.50f, 0.41f)
    val petalCount = 8
    for (i in 0 until petalCount) {
        val angle = i * (360f / petalCount)
        rotate(degrees = angle, pivot = center) {
            drawOval(
                color = PlantPalette.CreamWhite,
                topLeft = Offset(center.x - 0.065f * u, center.y - 0.27f * u),
                size = Size(0.13f * u, 0.21f * u)
            )
            drawOval(
                color = PlantPalette.Outline,
                topLeft = Offset(center.x - 0.065f * u, center.y - 0.27f * u),
                size = Size(0.13f * u, 0.21f * u),
                style = stroke
            )
        }
    }

    drawCircle(PlantPalette.WarmYellow, radius = 0.11f * u, center = center)
    drawCircle(PlantPalette.Outline, radius = 0.11f * u, center = center, style = stroke)
}

private fun DrawScope.drawSunflower(m: CanvasMetrics, stroke: Stroke) {
    val u = m.u
    drawLine(PlantPalette.Outline, m.pt(0.50f, 0.89f), m.pt(0.50f, 0.46f), strokeWidth = stroke.width * 1.25f, cap = StrokeCap.Round)
    val leaf = Path().apply {
        val b = m.pt(0.50f, 0.77f)
        val c1 = m.pt(0.32f, 0.74f)
        val tip = m.pt(0.25f, 0.64f)
        val c2 = m.pt(0.41f, 0.64f)
        moveTo(b.x, b.y)
        quadraticBezierTo(c1.x, c1.y, tip.x, tip.y)
        quadraticBezierTo(c2.x, c2.y, b.x, b.y)
        close()
    }
    drawPath(leaf, PlantPalette.SageGreen)
    drawPath(leaf, PlantPalette.Outline, style = stroke)

    val center = m.pt(0.50f, 0.42f)
    val petalCount = 12
    for (i in 0 until petalCount) {
        val angle = i * (360f / petalCount)
        val petalColor = if (i % 2 == 0) PlantPalette.WarmYellow else PlantPalette.AmberGold
        rotate(degrees = angle, pivot = center) {
            val petal = Path().apply {
                moveTo(center.x, center.y - 0.12f * u)
                quadraticBezierTo(center.x - 0.08f * u, center.y - 0.24f * u, center.x, center.y - 0.31f * u)
                quadraticBezierTo(center.x + 0.08f * u, center.y - 0.24f * u, center.x, center.y - 0.12f * u)
                close()
            }
            drawPath(petal, petalColor)
            drawPath(petal, PlantPalette.Outline, style = stroke)
        }
    }

    drawCircle(PlantPalette.WoodBrown, radius = 0.145f * u, center = center)
    drawCircle(PlantPalette.Outline, radius = 0.145f * u, center = center, style = stroke)
    val dotOffsets = listOf(
        Offset(-0.045f * u, -0.03f * u),
        Offset(0.045f * u, -0.03f * u),
        Offset(0f, 0.045f * u)
    )
    for (d in dotOffsets) {
        drawCircle(PlantPalette.AmberGold, radius = 0.016f * u, center = center + d)
    }
}

private fun DrawScope.drawCamellia(m: CanvasMetrics, stroke: Stroke) {
    val u = m.u
    val center = m.pt(0.50f, 0.48f)
    for (angle in floatArrayOf(140f, 40f)) {
        rotate(degrees = angle, pivot = center) {
            val leaf = Path().apply {
                moveTo(center.x, center.y)
                quadraticBezierTo(center.x - 0.12f * u, center.y - 0.28f * u, center.x, center.y - 0.40f * u)
                quadraticBezierTo(center.x + 0.12f * u, center.y - 0.28f * u, center.x, center.y)
                close()
            }
            drawPath(leaf, PlantPalette.DeepPine)
            drawPath(leaf, PlantPalette.Outline, style = stroke)
        }
    }

    for (i in 0 until 6) {
        rotate(degrees = i * 60f, pivot = center) {
            val c = Offset(center.x, center.y - 0.16f * u)
            drawCircle(PlantPalette.Terracotta, radius = 0.15f * u, center = c)
            drawCircle(PlantPalette.Outline, radius = 0.15f * u, center = c, style = stroke)
        }
    }

    for (i in 0 until 5) {
        rotate(degrees = i * 72f + 18f, pivot = center) {
            val c = Offset(center.x, center.y - 0.09f * u)
            drawCircle(PlantPalette.SoftTerracotta, radius = 0.11f * u, center = c)
            drawCircle(PlantPalette.Outline, radius = 0.11f * u, center = c, style = stroke)
        }
    }

    drawCircle(PlantPalette.WarmYellow, radius = 0.065f * u, center = center)
    drawCircle(PlantPalette.Outline, radius = 0.065f * u, center = center, style = stroke)
}

private fun DrawScope.drawCherryBranch(m: CanvasMetrics, stroke: Stroke) {
    val u = m.u
    val branch = Path().apply {
        val b0 = m.pt(0.16f, 0.80f)
        val bc = m.pt(0.48f, 0.54f)
        val b1 = m.pt(0.84f, 0.30f)
        val s0 = m.pt(0.46f, 0.56f)
        val s1 = m.pt(0.36f, 0.34f)
        moveTo(b0.x, b0.y)
        quadraticBezierTo(bc.x, bc.y, b1.x, b1.y)
        moveTo(s0.x, s0.y)
        lineTo(s1.x, s1.y)
    }
    drawPath(branch, PlantPalette.WoodBrown, style = Stroke(width = stroke.width * 1.45f, cap = StrokeCap.Round))

    fun drawBlossom(c: Offset, scale: Float, fill: Color) {
        for (i in 0 until 5) {
            rotate(degrees = i * 72f, pivot = c) {
                val pCenter = Offset(c.x, c.y - 0.095f * u * scale)
                drawCircle(fill, radius = 0.085f * u * scale, center = pCenter)
                drawCircle(PlantPalette.Outline, radius = 0.085f * u * scale, center = pCenter, style = stroke)
            }
        }
        drawCircle(PlantPalette.WarmYellow, radius = 0.045f * u * scale, center = c)
        drawCircle(PlantPalette.Outline, radius = 0.045f * u * scale, center = c, style = stroke)
    }

    drawBlossom(m.pt(0.35f, 0.34f), 0.88f, PlantPalette.PaleBlossom)
    drawBlossom(m.pt(0.65f, 0.48f), 1.05f, PlantPalette.CherryPink)

    val bud = m.pt(0.81f, 0.25f)
    drawCircle(PlantPalette.CherryPink, radius = 0.055f * u, center = bud)
    drawCircle(PlantPalette.Outline, radius = 0.055f * u, center = bud, style = stroke)
}

private fun DrawScope.drawGinkgo(m: CanvasMetrics, stroke: Stroke) {
    val u = m.u
    fun drawFanLeaf(base: Offset, tilt: Float, scale: Float, fill: Color) {
        rotate(degrees = tilt, pivot = base) {
            drawLine(
                color = PlantPalette.Outline,
                start = Offset(base.x, base.y + 0.17f * u * scale),
                end = base,
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            val fan = Path().apply {
                moveTo(base.x, base.y)
                lineTo(base.x - 0.24f * u * scale, base.y - 0.24f * u * scale)
                quadraticBezierTo(
                    base.x - 0.14f * u * scale, base.y - 0.42f * u * scale,
                    base.x - 0.025f * u * scale, base.y - 0.36f * u * scale
                )
                lineTo(base.x, base.y - 0.27f * u * scale)
                lineTo(base.x + 0.025f * u * scale, base.y - 0.36f * u * scale)
                quadraticBezierTo(
                    base.x + 0.14f * u * scale, base.y - 0.42f * u * scale,
                    base.x + 0.24f * u * scale, base.y - 0.24f * u * scale
                )
                close()
            }
            drawPath(fan, fill)
            drawPath(fan, PlantPalette.Outline, style = stroke)
            drawLine(PlantPalette.Outline, base, Offset(base.x - 0.10f * u * scale, base.y - 0.26f * u * scale), strokeWidth = stroke.width * 0.6f, cap = StrokeCap.Round)
            drawLine(PlantPalette.Outline, base, Offset(base.x + 0.10f * u * scale, base.y - 0.26f * u * scale), strokeWidth = stroke.width * 0.6f, cap = StrokeCap.Round)
        }
    }

    drawFanLeaf(m.pt(0.60f, 0.66f), tilt = 22f, scale = 0.90f, fill = PlantPalette.WarmYellow)
    drawFanLeaf(m.pt(0.41f, 0.68f), tilt = -18f, scale = 1.02f, fill = PlantPalette.AmberGold)
}

private fun DrawScope.drawPineBonsai(m: CanvasMetrics, stroke: Stroke) {
    val u = m.u
    val pot = Path().apply {
        val p1 = m.pt(0.28f, 0.71f)
        val p2 = m.pt(0.72f, 0.71f)
        val p3 = m.pt(0.66f, 0.86f)
        val p4 = m.pt(0.34f, 0.86f)
        moveTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        lineTo(p4.x, p4.y)
        close()
    }
    drawPath(pot, PlantPalette.Terracotta)
    drawPath(pot, PlantPalette.Outline, style = stroke)
    drawRoundRect(
        color = PlantPalette.SoftTerracotta,
        topLeft = m.pt(0.25f, 0.67f),
        size = Size(0.50f * u, 0.065f * u),
        cornerRadius = CornerRadius(0.02f * u, 0.02f * u)
    )
    drawRoundRect(
        color = PlantPalette.Outline,
        topLeft = m.pt(0.25f, 0.67f),
        size = Size(0.50f * u, 0.065f * u),
        cornerRadius = CornerRadius(0.02f * u, 0.02f * u),
        style = stroke
    )

    val trunk = Path().apply {
        val p0 = m.pt(0.48f, 0.67f)
        val c1 = m.pt(0.38f, 0.56f)
        val c2 = m.pt(0.62f, 0.45f)
        val p1 = m.pt(0.50f, 0.31f)
        moveTo(p0.x, p0.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, p1.x, p1.y)
    }
    drawPath(trunk, PlantPalette.WoodBrown, style = Stroke(width = stroke.width * 1.65f, cap = StrokeCap.Round))

    fun drawCloud(cx: Float, cy: Float, rx: Float, ry: Float, fill: Color) {
        val c = m.pt(cx, cy)
        drawOval(fill, topLeft = Offset(c.x - rx * u, c.y - ry * u), size = Size(rx * 2 * u, ry * 2 * u))
        drawOval(PlantPalette.Outline, topLeft = Offset(c.x - rx * u, c.y - ry * u), size = Size(rx * 2 * u, ry * 2 * u), style = stroke)
    }

    drawCloud(0.31f, 0.47f, 0.16f, 0.09f, PlantPalette.DeepPine)
    drawCloud(0.69f, 0.41f, 0.15f, 0.09f, PlantPalette.DeepPine)
    drawCloud(0.50f, 0.27f, 0.22f, 0.11f, PlantPalette.SageGreen)
}

private fun DrawScope.drawTreeOfLight(m: CanvasMetrics, stroke: Stroke) {
    val u = m.u
    val trunk = Path().apply {
        val p0 = m.pt(0.41f, 0.86f)
        val c1 = m.pt(0.46f, 0.68f)
        val p1 = m.pt(0.45f, 0.48f)
        val p2 = m.pt(0.55f, 0.48f)
        val c2 = m.pt(0.54f, 0.68f)
        val p3 = m.pt(0.59f, 0.86f)
        moveTo(p0.x, p0.y)
        quadraticBezierTo(c1.x, c1.y, p1.x, p1.y)
        lineTo(p2.x, p2.y)
        quadraticBezierTo(c2.x, c2.y, p3.x, p3.y)
        close()
    }
    drawPath(trunk, PlantPalette.WoodBrown)
    drawPath(trunk, PlantPalette.Outline, style = stroke)

    val puffs = listOf(
        Triple(m.pt(0.31f, 0.43f), 0.17f * u, PlantPalette.DeepPine),
        Triple(m.pt(0.69f, 0.43f), 0.17f * u, PlantPalette.DeepPine),
        Triple(m.pt(0.38f, 0.29f), 0.18f * u, PlantPalette.SageGreen),
        Triple(m.pt(0.62f, 0.29f), 0.18f * u, PlantPalette.SageGreen),
        Triple(m.pt(0.50f, 0.36f), 0.21f * u, PlantPalette.SproutGreen),
        Triple(m.pt(0.50f, 0.23f), 0.16f * u, PlantPalette.SproutGreen)
    )
    for ((center, radius, color) in puffs) {
        drawCircle(color, radius = radius, center = center)
        drawCircle(PlantPalette.Outline, radius = radius, center = center, style = stroke)
    }

    fun drawSparkle(c: Offset, r: Float) {
        val star = Path().apply {
            for (k in 0 until 4) {
                val a = k * (PI / 2.0)
                val tipX = c.x + (cos(a) * r).toFloat()
                val tipY = c.y + (sin(a) * r).toFloat()
                val midA = a + PI / 4.0
                val inX = c.x + (cos(midA) * r * 0.34).toFloat()
                val inY = c.y + (sin(midA) * r * 0.34).toFloat()
                if (k == 0) moveTo(tipX, tipY) else lineTo(tipX, tipY)
                lineTo(inX, inY)
            }
            close()
        }
        drawPath(star, PlantPalette.GlowGold)
    }

    drawSparkle(m.pt(0.37f, 0.29f), 0.055f * u)
    drawSparkle(m.pt(0.54f, 0.21f), 0.060f * u)
    drawSparkle(m.pt(0.65f, 0.39f), 0.050f * u)
    drawCircle(PlantPalette.CreamWhite, radius = 0.020f * u, center = m.pt(0.45f, 0.41f))
    drawCircle(PlantPalette.GlowGold, radius = 0.022f * u, center = m.pt(0.24f, 0.22f))
    drawCircle(PlantPalette.GlowGold, radius = 0.022f * u, center = m.pt(0.77f, 0.20f))
}
